package com.skippit.repository.role;

import com.skippit.model.role.Role;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author TnT
 */
@Repository
public interface RoleRepository extends AbstractRepository<Role> {
	Role findOneByCode(String code);
	List<Role> findAllByCodeIn(List<String> codes);
}
