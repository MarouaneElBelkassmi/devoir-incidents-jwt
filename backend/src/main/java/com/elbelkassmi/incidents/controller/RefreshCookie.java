package com.elbelkassmi.incidents.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Cookie HttpOnly : le JavaScript de la page ne peut pas lire le refresh token. */
@Component
public class RefreshCookie {

    static final String NAME = "refresh_token";

    private final Duration validity;
    private final boolean secure;

    public RefreshCookie(@Value("${jwt.refresh-expiration}") Duration validity, @Value("${jwt.cookie-secure}") boolean secure) {
        this.validity = validity;
        this.secure = secure;
    }

    String create(String token) {
        return build(token, validity);
    }

    String clear() {
        return build("", Duration.ZERO);
    }

    private String build(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true).secure(secure).sameSite("Strict").path("/auth").maxAge(maxAge)
                .build().toString();
    }
}
