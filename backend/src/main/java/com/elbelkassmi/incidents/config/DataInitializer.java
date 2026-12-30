package com.elbelkassmi.incidents.config;

import com.elbelkassmi.incidents.entity.Role;
import com.elbelkassmi.incidents.entity.User;
import com.elbelkassmi.incidents.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Cree les comptes ADMIN et TECHNICIAN, impossibles a obtenir par l'inscription. */
@Configuration
@ConditionalOnProperty("app.seed.enabled")
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder,
                                @Value("${app.seed.admin-password}") String adminPassword,
                                @Value("${app.seed.technician-password}") String technicianPassword) {
        return args -> {
            if (users.count() > 0) {
                return;
            }
            users.save(new User("Administrateur", "admin@incidents.ma", encoder.encode(adminPassword), Role.ADMIN));
            users.save(new User("Technicien A", "tech.a@incidents.ma", encoder.encode(technicianPassword), Role.TECHNICIAN));
            users.save(new User("Technicien B", "tech.b@incidents.ma", encoder.encode(technicianPassword), Role.TECHNICIAN));
        };
    }
}
