package com.elbelkassmi.incidents.repository;

import com.elbelkassmi.incidents.entity.RefreshToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** Renvoie 1 pour un seul appelant : un refresh token ne sert donc qu'une fois. */
    @Modifying
    @Query("delete from RefreshToken t where t.tokenHash = :hash")
    int deleteByHash(String hash);

    @Modifying
    @Query("delete from RefreshToken t where t.user.id = :userId")
    void deleteAllOfUser(Long userId);

    @Modifying
    @Query("delete from RefreshToken t where t.expiresAt < :now")
    void deleteExpired(Instant now);
}
