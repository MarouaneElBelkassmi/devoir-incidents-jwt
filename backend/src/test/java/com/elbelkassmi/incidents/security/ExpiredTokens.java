package com.elbelkassmi.incidents.security;

import com.elbelkassmi.incidents.entity.User;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Aide de test : fabrique un JWT correctement signe mais deja expire. */
@Component
public class ExpiredTokens {
    private final JwtService jwtService;

    ExpiredTokens(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public String forUser(User user) {
        return jwtService.generateToken(user, Duration.ofMinutes(-1));
    }
}
