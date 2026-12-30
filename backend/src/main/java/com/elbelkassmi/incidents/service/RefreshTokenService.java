package com.elbelkassmi.incidents.service;

import com.elbelkassmi.incidents.entity.RefreshToken;
import com.elbelkassmi.incidents.entity.User;
import com.elbelkassmi.incidents.exception.ApiException;
import com.elbelkassmi.incidents.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

/** Refresh tokens opaques, stockes haches et utilisables une seule fois (rotation). */
@Service
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final Duration validity;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository repository, @Value("${jwt.refresh-expiration}") Duration validity) {
        this.repository = repository;
        this.validity = validity;
    }

    public String create(User user) {
        repository.deleteExpired(Instant.now());
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new RefreshToken(hash(token), user, Instant.now().plus(validity)));
        return token;
    }

    /** Valide et supprime le token presente, puis renvoie son proprietaire. */
    public User consume(String token) {
        ApiException expired = ApiException.unauthorized("Session expirée, reconnectez-vous");
        if (token == null) {
            throw expired;
        }
        String hash = hash(token);
        RefreshToken stored = repository.findByTokenHash(hash).orElseThrow(() -> expired);
        User user = stored.getUser();
        boolean valid = stored.getExpiresAt().isAfter(Instant.now()) && user.isEnabled();
        if (repository.deleteByHash(hash) == 0 || !valid) {
            throw expired;
        }
        return user;
    }

    public void revoke(String token) {
        if (token != null) {
            repository.deleteByHash(hash(token));
        }
    }

    public void revokeAll(User user) {
        repository.deleteAllOfUser(user.getId());
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
