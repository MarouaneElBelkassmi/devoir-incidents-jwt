package com.elbelkassmi.incidents.service;

import com.elbelkassmi.incidents.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class PasswordPolicy {

    private final PasswordEncoder encoder;

    /** BCrypt n'accepte que 72 octets : un caractere accentue en compte deux. */
    public String encode(String rawPassword) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw ApiException.badRequest("Mot de passe trop long");
        }
        return encoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String hash) {
        return encoder.matches(rawPassword, hash);
    }
}
