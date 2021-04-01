package com.tnt.skipper.repository.role;

import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.repository.AbstractRepository;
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
