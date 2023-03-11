package com.tnt.skipper.repository.user;

import com.tnt.skipper.model.user.RefreshToken;
import com.tnt.skipper.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    Optional<RefreshToken> findByToken(String token);

    @Modifying
    int deleteByToken(String token);

    @Modifying
    int deleteByUser(User user);
}
