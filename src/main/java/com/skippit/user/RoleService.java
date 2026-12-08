package com.skippit.user;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService extends AbstractService<Role, RoleRepository> {
    public RoleService(RoleRepository repo) {
        super(repo);
    }

    public Role findOneByCode(String code) {
        return repo.findOneByCode(code);
    }

    public List<Role> findAllByCodes(List<String> codes) {
        return repo.findAllByCodeIn(codes);
    }
}
