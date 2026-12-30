package com.elbelkassmi.incidents;

import com.elbelkassmi.incidents.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentsSecurityTest {

    private static final String PASSWORD = "Motdepasse1";
    private static final String INCIDENT = """
            {"title":"Poste lent","description":"Comportement suspect","category":"MALWARE","priority":"HIGH"}""";

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired com.elbelkassmi.incidents.security.ExpiredTokens expiredTokens;
    @Value("${app.seed.admin-password}") String adminPassword;
    @Value("${app.seed.technician-password}") String techPassword;

    /** Connexions reutilisees entre les tests : BCrypt est volontairement lent. */
    static String admin, techA, techB;
    String employee1, employee2, email1;

    @BeforeEach
    void accounts() throws Exception {
        email1 = newEmail();
        String email2 = newEmail();
        register(email1).andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("EMPLOYEE"));
        register(email2).andExpect(status().isCreated());
        employee1 = token(email1, PASSWORD);
        employee2 = token(email2, PASSWORD);
        if (admin == null) {
            admin = token("admin@incidents.ma", adminPassword);
            techA = token("tech.a@incidents.ma", techPassword);
            techB = token("tech.b@incidents.ma", techPassword);
        }
    }

    // --- Section 25 : tests de securite obligatoires ---

    @Test @DisplayName("1. sans JWT -> 401")
    void withoutToken() throws Exception {
        mvc.perform(get("/api/profile")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentification requise"));
    }

    @Test @DisplayName("2. JWT invalide, falsifie ou non signe -> 401")
    void invalidToken() throws Exception {
        String[] parts = employee1.split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1])).replace("EMPLOYEE", "ADMIN");
        String forged = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
        String none = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"none\"}".getBytes());
        for (String bad : new String[]{"abc.def.ghi", "", parts[0] + "." + forged + "." + parts[2], none + "." + forged + "."}) {
            call(get("/api/profile"), bad, null).andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Token invalide"));
        }
    }

    @Test @DisplayName("3. JWT expire -> 401")
    void expiredToken() throws Exception {
        String expired = expiredTokens.forUser(users.findByEmail(email1).orElseThrow());
        call(get("/api/profile"), expired, null).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Token expiré"));
    }

    @Test @DisplayName("4. EMPLOYEE sur les routes ADMIN -> 403")
    void employeeOnAdminRoutes() throws Exception {
        long id = createIncident(employee1);
        for (String url : new String[]{"/api/admin/users", "/api/admin/statistics", "/api/incidents", "/api/incidents/assigned"}) {
            call(get(url), employee1, null).andExpect(status().isForbidden());
        }
        call(put("/api/incidents/" + id + "/assign/" + techId("a")), employee1, null).andExpect(status().isForbidden());
        call(put("/api/incidents/" + id + "/status"), employee1, "{\"status\":\"IN_PROGRESS\"}").andExpect(status().isForbidden());
        call(get("/api/admin/users"), techA, null).andExpect(status().isForbidden());
    }

    @Test @DisplayName("5. EMPLOYEE sur l'incident d'un autre -> 403")
    void employeeOnForeignIncident() throws Exception {
        long id = createIncident(employee2);
        call(get("/api/incidents/" + id), employee1, null).andExpect(status().isForbidden());
        call(get("/api/incidents/" + id), employee2, null).andExpect(status().isOk());
        call(get("/api/incidents/my"), employee1, null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test @DisplayName("6. TECHNICIAN sur un incident non affecte -> 403")
    void technicianOnForeignIncident() throws Exception {
        long id = createIncident(employee1);
        assign(id).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ASSIGNED"));
        call(put("/api/incidents/" + id + "/status"), techB, "{\"status\":\"IN_PROGRESS\"}").andExpect(status().isForbidden());
        call(post("/api/incidents/" + id + "/comments"), techB, "{\"content\":\"x\"}").andExpect(status().isForbidden());
        call(get("/api/incidents/" + id), techB, null).andExpect(status().isForbidden());
    }

    @Test @DisplayName("7. compte desactive : connexion, token et refresh refuses")
    void disabledUser() throws Exception {
        Cookie refresh = login(email1, PASSWORD).andReturn().getResponse().getCookie("refresh_token");
        long id = users.findByEmail(email1).orElseThrow().getId();
        call(put("/api/admin/users/" + id + "/disable"), admin, null).andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(false));
        login(email1, PASSWORD).andExpect(status().isForbidden());
        login(email1, "mauvais-mdp").andExpect(status().isUnauthorized());
        call(get("/api/profile"), employee1, null).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Compte désactivé"));
        mvc.perform(post("/auth/refresh").cookie(refresh)).andExpect(status().isUnauthorized());
        call(put("/api/admin/users/" + id + "/enable"), admin, null).andExpect(status().isOk());
        login(email1, PASSWORD).andExpect(status().isOk());
    }

    @Test @DisplayName("8. email deja utilise -> 409, meme avec une autre casse")
    void duplicateEmail() throws Exception {
        register(email1.toUpperCase()).andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("Email déjà utilisé"));
    }

    @Test @DisplayName("9. donnees invalides -> 400")
    void invalidData() throws Exception {
        call(post("/api/incidents"), employee1, "{\"title\":\" \",\"description\":\"\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists()).andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.priority").exists());
        call(post("/api/incidents"), employee1, INCIDENT.replace("HIGH", "URGENT")).andExpect(status().isBadRequest());
        send(post("/auth/register"), "{\"fullName\":\"A\",\"email\":\"pas-un-email\",\"password\":\"court\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists()).andExpect(jsonPath("$.errors.password").exists());
    }

    // --- Regles metier ---

    @Test @DisplayName("Le role envoye a l'inscription est ignore et le mot de passe est hache")
    void roleCannotBeChosen() throws Exception {
        String email = newEmail();
        send(post("/auth/register"), "{\"fullName\":\"Pirate\",\"email\":\"%s\",\"password\":\"%s\",\"role\":\"ADMIN\"}".formatted(email, PASSWORD))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("EMPLOYEE")).andExpect(jsonPath("$.password").doesNotExist());
        assertThat(users.findByEmail(email).orElseThrow().getPassword()).startsWith("$2a$");
    }

    @Test @DisplayName("Cycle complet : affectation, statuts, note, historique, cloture definitive")
    void fullWorkflow() throws Exception {
        long id = createIncident(employee1);
        String statusUrl = "/api/incidents/" + id + "/status";
        call(put(statusUrl), admin, "{\"status\":\"IN_PROGRESS\"}").andExpect(status().isConflict());
        assign(id).andExpect(status().isOk());
        assign(id).andExpect(status().isConflict());
        call(put(statusUrl), techA, "{\"status\":\"CLOSED\"}").andExpect(status().isConflict());
        call(put(statusUrl), techA, "{\"status\":\"IN_PROGRESS\"}").andExpect(status().isOk());
        call(post("/api/incidents/" + id + "/comments"), techA, "{\"content\":\"Le poste a été isolé du réseau.\"}").andExpect(status().isCreated());
        call(put(statusUrl), techA, "{\"status\":\"RESOLVED\"}").andExpect(status().isOk());
        call(get("/api/incidents/" + id), employee1, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.incident.status").value("RESOLVED"))
                .andExpect(jsonPath("$.comments.length()").value(1))
                .andExpect(jsonPath("$.history.length()").value(6))
                .andExpect(jsonPath("$.history[1].detail").value("Affecté à Technicien A"))
                .andExpect(jsonPath("$.allowedStatuses.length()").value(0));
        call(put(statusUrl), admin, "{\"status\":\"CLOSED\"}").andExpect(status().isOk());
        call(put(statusUrl), admin, "{\"status\":\"IN_PROGRESS\"}").andExpect(status().isConflict());
        call(post("/api/incidents/" + id + "/comments"), techA, "{\"content\":\"x\"}").andExpect(status().isConflict());
    }

    @Test @DisplayName("Affectation : uniquement a un technicien existant, erreurs 404")
    void assignRules() throws Exception {
        long id = createIncident(employee1);
        long employeeId = users.findByEmail(email1).orElseThrow().getId();
        call(put("/api/incidents/" + id + "/assign/" + employeeId), admin, null).andExpect(status().isBadRequest());
        call(put("/api/incidents/" + id + "/assign/999999"), admin, null).andExpect(status().isNotFound());
        call(get("/api/incidents/999999"), admin, null).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.message").value("Incident introuvable"));
        call(get("/api/incidents/abc"), admin, null).andExpect(status().isBadRequest());
    }

    @Test @DisplayName("Refresh token : HttpOnly, rotation, deconnexion")
    void refreshToken() throws Exception {
        Cookie first = login(email1, PASSWORD).andExpect(cookie().httpOnly("refresh_token", true)).andReturn().getResponse().getCookie("refresh_token");
        Cookie second = mvc.perform(post("/auth/refresh").cookie(first)).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists()).andReturn().getResponse().getCookie("refresh_token");
        mvc.perform(post("/auth/refresh").cookie(first)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/logout").cookie(second)).andExpect(status().isNoContent()).andExpect(cookie().maxAge("refresh_token", 0));
        mvc.perform(post("/auth/refresh").cookie(second)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh")).andExpect(status().isUnauthorized());
    }

    @Test @DisplayName("Profil : changement d'email (nouveau token) et de mot de passe")
    void profile() throws Exception {
        String email = newEmail();
        String body = call(put("/api/profile"), employee1, "{\"fullName\":\"Nouveau Nom\",\"email\":\"%s\"}".formatted(email))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String fresh = JsonPath.read(body, "$.token");
        call(get("/api/profile"), fresh, null).andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));
        // L'ancien email est repris par un autre compte : l'ancien token ne doit pas y donner acces
        register(email1).andExpect(status().isCreated());
        call(get("/api/profile"), employee1, null).andExpect(status().isUnauthorized());

        String change = "{\"oldPassword\":\"%s\",\"newPassword\":\"Nouveau2026\",\"confirmPassword\":\"%s\"}";
        call(put("/api/profile/password"), fresh, change.formatted("faux", "Nouveau2026")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ancien mot de passe incorrect"));
        call(put("/api/profile/password"), fresh, change.formatted(PASSWORD, "Different1")).andExpect(status().isBadRequest());
        call(put("/api/profile/password"), fresh, change.formatted(PASSWORD, "Nouveau2026")).andExpect(status().isNoContent());
        login(email, PASSWORD).andExpect(status().isUnauthorized());
        login(email, "Nouveau2026").andExpect(status().isOk());
    }

    @Test @DisplayName("Statistiques ADMIN et protection de son propre compte")
    void administration() throws Exception {
        call(get("/api/admin/statistics"), admin, null).andExpect(status().isOk()).andExpect(jsonPath("$.technicians").value(2));
        long adminId = users.findByEmail("admin@incidents.ma").orElseThrow().getId();
        call(put("/api/admin/users/" + adminId + "/disable"), admin, null).andExpect(status().isConflict());
    }

    @Test @DisplayName("CORS : seule l'application React est autorisee")
    void cors() throws Exception {
        mvc.perform(options("/api/profile").header("Origin", "http://localhost:5173").header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(options("/api/profile").header("Origin", "http://pirate.test").header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    // --- Outils ---

    private static String newEmail() {
        return "u" + UUID.randomUUID().toString().substring(0, 12) + "@test.ma";
    }

    private long techId(String letter) {
        return users.findByEmail("tech." + letter + "@incidents.ma").orElseThrow().getId();
    }

    private ResultActions assign(long id) throws Exception {
        return call(put("/api/incidents/" + id + "/assign/" + techId("a")), admin, null);
    }

    private long createIncident(String token) throws Exception {
        String body = call(post("/api/incidents"), token, INCIDENT).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN")).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private ResultActions register(String email) throws Exception {
        return send(post("/auth/register"), "{\"fullName\":\"Employe Test\",\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD));
    }

    private ResultActions login(String email, String password) throws Exception {
        return send(post("/auth/login"), "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password));
    }

    private String token(String email, String password) throws Exception {
        return JsonPath.read(login(email, password).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.token");
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions call(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
        request.header("Authorization", "Bearer " + token);
        return json == null ? mvc.perform(request) : send(request, json);
    }
}
