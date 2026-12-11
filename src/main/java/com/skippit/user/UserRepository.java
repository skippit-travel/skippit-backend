package com.skippit.user;

import com.skippit.common.AbstractRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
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
    Optional<User> findByCredentialsAppleId(String appleId);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles role WHERE role.code = :code AND u.status NOT IN (com.skippit.common.Status.DISABLED, com.skippit.common.Status.DELETED)")
    List<User> findAllActiveByRole(@Param("code") String code);

    @Query("SELECT u FROM User u WHERE lower(u.credentials.email) = :email AND u.confirmedEmail = :email ORDER BY u.id")
    List<User> findAllByConfirmedEmail(@Param("email") String email);

    @Query("""
            SELECT u.locale FROM User u
            WHERE u.locale IS NOT NULL AND :email IN (
                lower(u.credentials.email), lower(u.credentials.facebookEmail), lower(u.credentials.twitterEmail),
                lower(u.credentials.googleEmail), lower(u.credentials.appleEmail)
            )
            ORDER BY CASE WHEN lower(u.credentials.email) = :email THEN 0 ELSE 1 END, u.id
            """)
    List<Locale> findLocalesByContactEmail(@Param("email") String email);
}
