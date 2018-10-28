package com.tnt.skipper.service.account.business.assoc;

import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.repository.account.business.assoc.UserBusinessAccountAssocRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(UserBusinessAccountAssocService.SPRING_KEY)
public class UserBusinessAccountAssocService extends AbstractService<UserBusinessAccountAssoc, UserBusinessAccountAssocRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.assoc.UserBusinessAccountAssocService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public UserBusinessAccountAssocService(UserBusinessAccountAssocRepository repo) {
        super(repo);
    }
}
