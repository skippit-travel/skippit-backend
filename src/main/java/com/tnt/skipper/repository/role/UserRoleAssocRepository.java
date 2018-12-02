package com.tnt.skipper.repository.role;

import com.tnt.skipper.model.role.UserRoleAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface UserRoleAssocRepository extends AbstractRepository<UserRoleAssoc> {
    List<UserRoleAssoc> findAllByUserId(Long id);
}
