package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.account.business.SkipperAccount;
import com.tnt.skipper.model.account.business.UserBusinessAccountAssoc;
import com.tnt.skipper.model.language.BusinessAccountLanguageAssoc;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.SkipperAccountRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.service.language.BusinessAccountLanguageAssocService;
import com.tnt.skipper.service.language.LanguageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(SkipperAccountService.SPRING_KEY)
public class SkipperAccountService extends AbstractService<SkipperAccount, SkipperAccountRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.SkipperAccountService";

    private Logger logger = LoggerFactory.getLogger(SkipperAccountService.class);

    private LanguageService languageService;
    private UserBusinessAccountAssocService userAccountAssocService;
    private BusinessAccountLanguageAssocService businessAccountLanguageAssocService;

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public SkipperAccountService(
            SkipperAccountRepository repo,
            LanguageService languageService,
            UserBusinessAccountAssocService userAccountAssocService,
            BusinessAccountLanguageAssocService businessAccountLanguageAssocService) {
        super(repo);
        this.languageService = languageService;
        this.userAccountAssocService = userAccountAssocService;
        this.businessAccountLanguageAssocService = businessAccountLanguageAssocService;
    }

    /**
     * Create new SkipperAccount
     * Create new UserBusinessAccountAssoc
     * Create new BusinessAccountLanguageAssoc
     *
     * @param user
     * @param dto
     * @return
     */
    public SkipperAccount createAccount(User user, SkipperAccountDto dto) {

        // Save new SkipperAccount
        SkipperAccount account = save(new SkipperAccount(dto));
        logger.info("Created skipper account with id: " + account.getId());

        // Save new User - Skipper association
        UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
        userAccountAssocService.save(ubaAssoc);
        logger.info("Created association between user: " + user.getId() + " and skipper account: " + account.getId() + " with assoc id: " + ubaAssoc.getId());

        // Save new SkipperAccount - Language association
        List<Language> langs = languageService.findByIdIn(dto.getLanguages());
        List<BusinessAccountLanguageAssoc> langAssocs = langs
                .stream()
                .map(lang -> new BusinessAccountLanguageAssoc(account, lang))
                .collect(Collectors.toList());
        businessAccountLanguageAssocService.save(langAssocs);
        logger.info("Created association between skipper account: " + account.getId() +
                " and languages: " + String.join(",", langs.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())) +
                " with assoc ids: " + String.join(",", langAssocs.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

        // Return new SkipperAccount
        return account;
    }
}
