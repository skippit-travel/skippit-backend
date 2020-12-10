package com.tnt.skipper.repository.role;

import com.tnt.skipper.model.role.UserRoleAssoc;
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
