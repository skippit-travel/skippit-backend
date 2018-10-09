package com.tnt.skipper.service.account.business;

import com.tnt.skipper.model.account.business.HostessAccount;
import com.tnt.skipper.repository.account.business.HostessAccountRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(HostessAccountService.SPRING_KEY)
public class HostessAccountService extends AbstractService<HostessAccount, HostessAccountRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.HostessAccountService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public HostessAccountService(HostessAccountRepository repo) {
        super(repo);
    }
}
