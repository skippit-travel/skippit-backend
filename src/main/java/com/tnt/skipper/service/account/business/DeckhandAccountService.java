package com.tnt.skipper.service.account.business;

import com.tnt.skipper.model.account.business.DeckhandAccount;
import com.tnt.skipper.repository.account.business.DeckhandAccountRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(DeckhandAccountService.SPRING_KEY)
public class DeckhandAccountService extends AbstractService<DeckhandAccount, DeckhandAccountRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.DeckhandAccountService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public DeckhandAccountService(DeckhandAccountRepository repo) {
        super(repo);
    }
}
