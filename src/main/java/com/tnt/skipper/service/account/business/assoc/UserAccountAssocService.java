package com.tnt.skipper.service.account.business.assoc;

import com.tnt.skipper.model.account.business.assoc.UserAccountAssoc;
import com.tnt.skipper.repository.account.business.assoc.UserAccountAssocRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(UserAccountAssocService.SPRING_KEY)
public class UserAccountAssocService extends AbstractService<UserAccountAssoc, UserAccountAssocRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.assoc.UserAccountAssocService";

    /**
     * Constructor
     *
     * @param repo UserAccountAssocRepository
     */
    @Autowired
    public UserAccountAssocService(UserAccountAssocRepository repo) {
        super(repo);
    }

    /**
     *
     * @param id The user id for which to find assoc
     * @return The assoc found
     */
    public UserAccountAssoc findByUserId(Long id) {
        return getRepo().findByUserId(id);
    }
}
