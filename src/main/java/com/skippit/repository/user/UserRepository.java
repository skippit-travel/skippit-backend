package com.skippit.repository.user;

import com.skippit.model.user.User;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Handle database operations for User table
 *
 * @author TnT
 */
@Repository
public interface UserRepository extends AbstractRepository<User> {
    Optional<User> findByCredentialsEmailIgnoreCase(String email);
    User findByConfirmationToken(String confirmationToken);
    Optional<User> findByForgotPasswordToken(String forgotPasswordToken);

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