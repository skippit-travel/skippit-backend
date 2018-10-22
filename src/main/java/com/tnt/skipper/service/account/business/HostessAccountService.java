package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.HostessAccountDto;
import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.account.business.DeckhandAccount;
import com.tnt.skipper.model.account.business.HostessAccount;
import com.tnt.skipper.model.account.business.UserBusinessAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.HostessAccountRepository;
import com.tnt.skipper.repository.language.BusinessAccountLanguageAssocRepository;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.location.BusinessAccountWorkingAreaAssocRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
import com.tnt.skipper.repository.tag.BusinessAccountCharacterAssocRepository;
import com.tnt.skipper.repository.tag.CharacterRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(HostessAccountService.SPRING_KEY)
public class HostessAccountService extends BusinessAccountService<HostessAccount, HostessAccountRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.HostessAccountService";

    private Logger logger = LoggerFactory.getLogger(HostessAccountService.class);

    private LanguageRepository languageRepo;
    private CharacterRepository characterRepo;
    private WorkingAreaRepository workingAreaRepo;
    private UserBusinessAccountAssocService userAccountAssocService;
    private BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo;
    private BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo;
    private BusinessAccountWorkingAreaAssocRepository businessAccountWorkingAreaAssocRepo;

    /**
     * Constructor
     *
     * @param repo
     * @param languageRepo
     * @param characterRepo
     * @param workingAreaRepo
     * @param userAccountAssocService
     * @param businessAccountLanguageAssocRepo
     * @param businessAccountCharacterAssocRepo
     * @param businessAccountWorkingAreaAssocRepo
     */
    @Autowired
    public HostessAccountService(
            HostessAccountRepository repo,
            LanguageRepository languageRepo,
            CharacterRepository characterRepo,
            WorkingAreaRepository workingAreaRepo,
            UserBusinessAccountAssocService userAccountAssocService,
            BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo,
            BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo,
            BusinessAccountWorkingAreaAssocRepository businessAccountWorkingAreaAssocRepo) {
		super(repo, languageRepo, characterRepo, workingAreaRepo, businessAccountLanguageAssocRepo, businessAccountCharacterAssocRepo, businessAccountWorkingAreaAssocRepo);
        this.languageRepo = languageRepo;
        this.characterRepo = characterRepo;
        this.workingAreaRepo = workingAreaRepo;
        this.userAccountAssocService = userAccountAssocService;
        this.businessAccountLanguageAssocRepo = businessAccountLanguageAssocRepo;
        this.businessAccountCharacterAssocRepo = businessAccountCharacterAssocRepo;
        this.businessAccountWorkingAreaAssocRepo = businessAccountWorkingAreaAssocRepo;
    }

    /**
     * Create new HostessAccount
     * Create new UserBusinessAccountAssoc
     * Create new BusinessAccountLanguageAssocs
     * Create new BusinessAccountWorkingAreaAssocs
     * Create new BusinessAccountCharacterAssocs
     *
     * @param user
     * @param dto
     * @return
     */
    public HostessAccount createAccount(User user, HostessAccountDto dto) {

        // Save new SkipperAccount
        HostessAccount account = save(new HostessAccount(dto));
        logger.info("Created skipper account with id: " + account.getId());

        // Save new User - Skipper association
        UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
        userAccountAssocService.save(ubaAssoc);
        logger.info("Created association between user: " + user.getId() + " and skipper account: " + account.getId() + " with assoc id: " + ubaAssoc.getId());

		// Create associations with Languages, Characters and WorkingAreas
        createAssociations(account, dto);

        // Return new HostessAccount
        return account;
    }

	/**
	 * Update account values and associations
	 *
	 * @param user
	 * @param dto
	 */
	public void updateAccount(User user, SkipperAccountDto dto) {

		// Get the account by id and copy values from dto
		HostessAccount account = findOne(dto.getId());
		account.fromDto(dto);
		save(account);

		// Create new associations
		createAssociations(account, dto);
	}
}
