package com.skippit.repository.role;

import com.skippit.model.role.UserRoleAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface UserRoleAssocRepository extends CrudRepository<UserRoleAssoc, UserRoleAssoc.ID> {
    List<UserRoleAssoc> findAllByUserId(Long id);
}
