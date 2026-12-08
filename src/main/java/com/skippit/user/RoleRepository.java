package com.skippit.user;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleRepository extends AbstractRepository<Role> {
    Role findOneByCode(String code);
    List<Role> findAllByCodeIn(List<String> codes);
}
