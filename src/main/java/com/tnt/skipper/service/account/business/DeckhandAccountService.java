package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.DeckhandAccountDto;
import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.account.business.DeckhandAccount;
import com.tnt.skipper.model.account.business.UserBusinessAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.DeckhandAccountRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountLanguageAssocRepository;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountWorkingAreaAssocRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountCharacterAssocRepository;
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
@Service(DeckhandAccountService.SPRING_KEY)
public class DeckhandAccountService extends BusinessAccountService<DeckhandAccount, DeckhandAccountRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.DeckhandAccountService";


    private Logger logger = LoggerFactory.getLogger(DeckhandAccountService.class);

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
    public DeckhandAccountService(
            DeckhandAccountRepository repo,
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
     * Create new DeckhandAccount
     * Create new UserBusinessAccountAssoc
     * Create new BusinessAccountLanguageAssocs
     * Create new BusinessAccountWorkingAreaAssocs
     * Create new BusinessAccountCharacterAssocs
     *
     * @param user
     * @param dto
     * @return
     */
    public DeckhandAccount createAccount(User user, DeckhandAccountDto dto) {

        // Save new SkipperAccount
        DeckhandAccount account = save(new DeckhandAccount(dto));
        logger.info("Created skipper account with id: " + account.getId());

        // Save new User - Skipper association
        UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
        userAccountAssocService.save(ubaAssoc);
        logger.info("Created association between user: " + user.getId() + " and skipper account: " + account.getId() + " with assoc id: " + ubaAssoc.getId());

        // Create associations with Languages, Characters and WorkingAreas
        createAssociations(account, dto);

        // Return new DeckhandAccount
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
		DeckhandAccount account = findOne(dto.getId());
		account.fromDto(dto);
		save(account);

		// Create new associations
		createAssociations(account, dto);
	}
}
