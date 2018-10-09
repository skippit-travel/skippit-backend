package com.tnt.skipper.service.account.business;

import com.tnt.skipper.model.account.business.UserBusinessAccountAssoc;
import com.tnt.skipper.repository.account.business.UserBusinessAccountAssocRepository;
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
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.UserBusinessAccountAssocService";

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
