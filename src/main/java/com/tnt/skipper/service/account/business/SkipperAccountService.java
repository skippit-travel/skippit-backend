package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.SkipperAccount;
import com.tnt.skipper.model.account.business.UserBusinessAccountAssoc;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountLicenceAssoc;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.SkipperAccountRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountLanguageAssocRepository;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountLicenceAssocRepository;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountWorkingAreaAssocRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountCharacterAssocRepository;
import com.tnt.skipper.repository.tag.CharacterRepository;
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
public class SkipperAccountService extends BusinessAccountService<SkipperAccount, SkipperAccountRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.SkipperAccountService";

    private Logger logger = LoggerFactory.getLogger(SkipperAccountService.class);

    private LicenceRepository licenceRepo;
    private LanguageRepository languageRepo;
	private CharacterRepository characterRepo;
	private WorkingAreaRepository workingAreaRepo;
    private UserBusinessAccountAssocService userAccountAssocService;
    private BusinessAccountLicenceAssocRepository businessAccountLicenceAssocRepo;
    private BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo;
	private BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo;
	private BusinessAccountWorkingAreaAssocRepository businessAccountWorkingAreaAssocRepo;

    /**
     * Constructor
     *
	 * @param repo
	 * @param licenceRepo
	 * @param languageRepo
	 * @param characterRepo
	 * @param workingAreaRepo
	 * @param userAccountAssocService
	 * @param businessAccountLicenceAssocRepo
	 * @param businessAccountLanguageAssocRepo
	 * @param businessAccountCharacterAssocRepo
	 * @param businessAccountWorkingAreaAssocRepo
	 */
    @Autowired
    public SkipperAccountService(
    		SkipperAccountRepository repo,
			LicenceRepository licenceRepo,
			LanguageRepository languageRepo,
			CharacterRepository characterRepo,
    		WorkingAreaRepository workingAreaRepo,
			UserBusinessAccountAssocService userAccountAssocService,
			BusinessAccountLicenceAssocRepository businessAccountLicenceAssocRepo,
			BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo,
			BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo,
			BusinessAccountWorkingAreaAssocRepository businessAccountWorkingAreaAssocRepo) {
        super(repo, languageRepo, characterRepo, workingAreaRepo, businessAccountLanguageAssocRepo, businessAccountCharacterAssocRepo, businessAccountWorkingAreaAssocRepo);
        this.licenceRepo = licenceRepo;
        this.languageRepo = languageRepo;
        this.characterRepo = characterRepo;
        this.workingAreaRepo = workingAreaRepo;
        this.userAccountAssocService = userAccountAssocService;
        this.businessAccountLicenceAssocRepo = businessAccountLicenceAssocRepo;
        this.businessAccountLanguageAssocRepo = businessAccountLanguageAssocRepo;
        this.businessAccountCharacterAssocRepo = businessAccountCharacterAssocRepo;
        this.businessAccountWorkingAreaAssocRepo = businessAccountWorkingAreaAssocRepo;
    }

    /**
     * Create new SkipperAccount
     * Create new UserBusinessAccountAssoc
     * Create new BusinessAccountLicenceAssoc
	 * Create new BusinessAccountLanguageAssocs
	 * Create new BusinessAccountWorkingAreaAssocs
	 * Create new BusinessAccountCharacterAssocs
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

		// Create associations with Licences, Languages, Characters and WorkingAreas
        createAssociations(account, dto);

        // Return new SkipperAccount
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
		SkipperAccount account = findOne(dto.getId());
		account.fromDto(dto);
		save(account);

		// Create new associations
		createAssociations(account, dto);
	}

	/**
	 * Create associations with Licences, Languages, Characters and WorkingAreas
	 *
	 * @param account
	 * @param dto
	 */
	@Override
	public void createAssociations(BusinessAccount account, BusinessAccountDto dto) {

		// Save new SkipperAccount - Licence association
		List<Licence> licences = licenceRepo.findByIdIn(((SkipperAccountDto) dto).getLicences());
		List<BusinessAccountLicenceAssoc> licenceAssocs = licences.stream().map(licence -> new BusinessAccountLicenceAssoc(account, licence)).collect(Collectors.toList());
		businessAccountLicenceAssocRepo.save(licenceAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and licences: " + String.join(",", licences.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		super.createAssociations(account, dto);
	}

	/**
	 *
	 * @param account
	 */
	@Override
	public void deleteAssociations(BusinessAccount account) {
		businessAccountLicenceAssocRepo.markDeleteByAccountId(account.getId());
		super.deleteAssociations(account);
	}
}
