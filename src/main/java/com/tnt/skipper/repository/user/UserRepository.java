package com.tnt.skipper.repository.user;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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

    @Query("SELECT u FROM User u " +
            "WHERE u.credentials.email = :socialEmail " +
            "OR u.credentials.facebookId = :socialId " +
            "OR u.credentials.twitterId = :socialId " +
            "OR u.credentials.googleId = :socialId " +
            "OR u.credentials.facebookEmail = :socialEmail " +
            "OR u.credentials.twitterEmail = :socialEmail " +
            "OR u.credentials.googleEmail = :socialEmail "
    )
    Optional<User> getUserBySocial(@Param("socialId") String socialId, @Param("socialEmail") String socialEmail);
}