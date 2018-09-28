package com.tnt.skipper.repository.user;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * Handle database operations for User table
 *
 * @author ato
 *
 */
@Repository
public interface UserRepository extends AbstractRepository<User> {

    User findByEmail(String email);
    User findByConfirmationToken(String confirmationToken);
}