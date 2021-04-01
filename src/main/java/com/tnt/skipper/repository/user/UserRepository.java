package com.tnt.skipper.repository.user;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 *
 * Handle database operations for User table
 *
 * @author TnT
 *
 */
@Repository
public interface UserRepository extends AbstractRepository<User> {
    Optional<User> findByEmailIgnoreCase(String email);
    User findByConfirmationToken(String confirmationToken);
    Optional<User> findByForgotPasswordToken(String forgotPasswordToken);
    Optional<User> findByEmailIgnoreCaseOrSocialEmailIgnoreCaseOrSocialId(
            @Param("email") String email,
            @Param("socialEmail") String socialEmail,
            @Param("socialId") String socialId
    );
}