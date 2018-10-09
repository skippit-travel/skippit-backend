package com.tnt.skipper.service.account.business;

import com.tnt.skipper.model.account.business.SkipperAccount;
import com.tnt.skipper.repository.account.business.SkipperAccountRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(SkipperAccountService.SPRING_KEY)
public class SkipperAccountService extends AbstractService<SkipperAccount, SkipperAccountRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.SkipperAccountService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public SkipperAccountService(SkipperAccountRepository repo) {
        super(repo);
    }
}
