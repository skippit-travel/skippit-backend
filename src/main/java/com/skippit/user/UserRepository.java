package com.skippit.user;

import com.skippit.common.AbstractRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends AbstractRepository<User> {
    @EntityGraph(attributePaths = "userDetails")
    Optional<User> findByCredentialsEmailIgnoreCase(String email);
    User findByConfirmationToken(String confirmationToken);
    @EntityGraph(attributePaths = "userDetails")
    Optional<User> findByForgotPasswordToken(String forgotPasswordToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findLockedById(Long id);

    Optional<User> findByCredentialsGoogleId(String googleId);
    Optional<User> findByCredentialsFacebookId(String facebookId);
    Optional<User> findByCredentialsTwitterId(String twitterId);

    @Query("SELECT u FROM User u " +
            "WHERE lower(u.credentials.email) = :email " +
            "OR lower(u.credentials.facebookEmail) = :email " +
            "OR lower(u.credentials.twitterEmail) = :email " +
            "OR lower(u.credentials.googleEmail) = :email " +
            "ORDER BY u.id"
    )
    List<User> findAllByAnyEmail(@Param("email") String email);
}
