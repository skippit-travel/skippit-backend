package com.skippit.user;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    @EntityGraph(attributePaths = "user.roles.permissions")
    Optional<RefreshToken> findByToken(String token);

    @Modifying
    int deleteByToken(String token);

    @Modifying
    int deleteByUser(User user);
}
