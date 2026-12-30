package com.elbelkassmi.incidents.service;

import com.elbelkassmi.incidents.dto.IncidentDtos.*;
import com.elbelkassmi.incidents.entity.*;
import com.elbelkassmi.incidents.exception.ApiException;
import com.elbelkassmi.incidents.repository.IncidentCommentRepository;
import com.elbelkassmi.incidents.repository.IncidentHistoryRepository;
import com.elbelkassmi.incidents.repository.IncidentRepository;
import com.elbelkassmi.incidents.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IncidentService {

    private final IncidentRepository incidents;
    private final IncidentHistoryRepository histories;
    private final IncidentCommentRepository comments;
    private final UserRepository users;
    private final CurrentUserService currentUser;

    public IncidentResponse create(IncidentRequest request) {
        User user = currentUser.get();
        Incident incident = new Incident();
        incident.setTitle(request.title().trim());
        incident.setDescription(request.description().trim());
        incident.setCategory(request.category());
        incident.setPriority(request.priority());
        incident.setCreatedBy(user);
        incidents.save(incident);
        log(incident, user, HistoryType.CREATED, "Incident créé");
        return IncidentResponse.of(incident);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> findMine() {
        return toResponses(incidents.findByCreatedByIdOrderByIdDesc(currentUser.get().getId()));
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> findAssignedToMe() {
        return toResponses(incidents.findByAssignedToIdOrderByIdDesc(currentUser.get().getId()));
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> findAll() {
        return toResponses(incidents.findAllByOrderByIdDesc());
    }

    @Transactional(readOnly = true)
    public IncidentDetails findDetails(Long id) {
        User user = currentUser.get();
        Incident incident = load(id);
        if (!canRead(incident, user)) {
            throw ApiException.forbidden("Accès interdit : cet incident ne vous concerne pas");
        }
        List<Status> allowed = canProcess(incident, user)
                ? incident.getStatus().nextStatuses().stream().sorted().toList() : List.of();
        return new IncidentDetails(IncidentResponse.of(incident),
                histories.findByIncidentIdOrderByIdAsc(id).stream().map(HistoryResponse::of).toList(),
                comments.findByIncidentIdOrderByIdAsc(id).stream().map(CommentResponse::of).toList(),
                allowed, isAssignedTo(incident, user) && incident.getStatus() != Status.CLOSED);
    }

    public IncidentResponse changeStatus(Long id, Status target) {
        User user = currentUser.get();
        Incident incident = load(id);
        if (!canProcess(incident, user)) {
            throw ApiException.forbidden("Accès interdit : cet incident ne vous est pas affecté");
        }
        Status previous = incident.getStatus();
        if (previous == Status.CLOSED) {
            throw ApiException.conflict("Un incident CLOSED ne peut plus être modifié");
        }
        if (!previous.nextStatuses().contains(target)) {
            throw ApiException.conflict("Changement de statut impossible : " + previous + " -> " + target);
        }
        incident.setStatus(target);
        touch(incident);
        log(incident, user, HistoryType.STATUS_CHANGED, previous + " -> " + target);
        return IncidentResponse.of(incident);
    }

    public IncidentResponse assign(Long id, Long technicianId) {
        User admin = currentUser.get();
        Incident incident = load(id);
        User technician = users.findById(technicianId)
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));
        if (technician.getRole() != Role.TECHNICIAN || !technician.isEnabled()) {
            throw ApiException.badRequest("L'utilisateur choisi n'est pas un technicien actif");
        }
        Status previous = incident.getStatus();
        if (previous == Status.RESOLVED || previous == Status.CLOSED) {
            throw ApiException.conflict("Un incident " + previous + " ne peut plus être affecté");
        }
        if (isAssignedTo(incident, technician)) {
            throw ApiException.conflict("L'incident est déjà affecté à ce technicien");
        }
        incident.setAssignedTo(technician);
        touch(incident);
        log(incident, admin, HistoryType.ASSIGNED, "Affecté à " + technician.getFullName());
        if (previous == Status.OPEN) {
            incident.setStatus(Status.ASSIGNED);
            log(incident, admin, HistoryType.STATUS_CHANGED, previous + " -> " + Status.ASSIGNED);
        }
        return IncidentResponse.of(incident);
    }

    public CommentResponse addComment(Long id, String content) {
        User user = currentUser.get();
        Incident incident = load(id);
        if (!isAssignedTo(incident, user)) {
            throw ApiException.forbidden("Accès interdit : cet incident ne vous est pas affecté");
        }
        if (incident.getStatus() == Status.CLOSED) {
            throw ApiException.conflict("Un incident CLOSED ne peut plus être modifié");
        }
        IncidentComment comment = comments.save(new IncidentComment(incident, user, content.trim()));
        touch(incident);
        log(incident, user, HistoryType.COMMENT_ADDED, "Note de traitement ajoutée");
        return CommentResponse.of(comment);
    }

    private Incident load(Long id) {
        return incidents.findWithUsersById(id).orElseThrow(() -> ApiException.notFound("Incident introuvable"));
    }

    private static boolean canRead(Incident incident, User user) {
        return user.getRole() == Role.ADMIN
                || incident.getCreatedBy().getId().equals(user.getId())
                || isAssignedTo(incident, user);
    }

    private static boolean canProcess(Incident incident, User user) {
        return user.getRole() == Role.ADMIN || isAssignedTo(incident, user);
    }

    private static boolean isAssignedTo(Incident incident, User user) {
        return incident.getAssignedTo() != null && incident.getAssignedTo().getId().equals(user.getId());
    }

    private static void touch(Incident incident) {
        incident.setUpdatedAt(LocalDateTime.now());
    }

    private void log(Incident incident, User author, HistoryType type, String detail) {
        histories.save(new IncidentHistory(incident, author, type, detail));
    }

    private static List<IncidentResponse> toResponses(List<Incident> list) {
        return list.stream().map(IncidentResponse::of).toList();
    }
}
