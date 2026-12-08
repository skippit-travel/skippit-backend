package com.skippit.service.role;

import com.skippit.model.role.Role;
import com.skippit.repository.role.RoleRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService extends AbstractService<Role, RoleRepository> {
    public RoleService(RoleRepository repo) {
        super(repo);
    }

    public Role findOneByCode(String code) {
        return getRepo().findOneByCode(code);
    }

    public List<Role> findAllByCodes(List<String> codes) {
        return getRepo().findAllByCodeIn(codes);
    }
}
