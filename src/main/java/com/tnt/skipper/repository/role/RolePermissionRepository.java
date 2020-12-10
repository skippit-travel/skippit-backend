package com.tnt.skipper.repository.role;

import com.tnt.skipper.model.role.RolePermissionAssoc;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface RolePermissionRepository extends CrudRepository<RolePermissionAssoc, RolePermissionAssoc.ID> {
}
