package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.account.business.SkipperAccount;
import com.tnt.skipper.model.account.business.UserBusinessAccountAssoc;
import com.tnt.skipper.model.language.BusinessAccountLanguageAssoc;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.BusinessAccountLicenceAssoc;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.BusinessAccountWorkingAreaAssoc;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.BusinessAccountCharacterAssoc;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.SkipperAccountRepository;
import com.tnt.skipper.repository.language.BusinessAccountLanguageAssocRepository;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.licence.BusinessAccountLicenceAssocRepository;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.repository.location.BusinessAccountWorkingAreaAssocRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
import com.tnt.skipper.repository.tag.BusinessAccountCharacterAssocRepository;
import com.tnt.skipper.repository.tag.CharacterRepository;
import com.tnt.skipper.service.AbstractService;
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
        super(repo);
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

        // Save new SkipperAccount - Licence association
        List<Licence> licences = licenceRepo.findByIdIn(dto.getLicences());
        List<BusinessAccountLicenceAssoc> licenceAssocs = licences.stream().map(licence -> new BusinessAccountLicenceAssoc(account, licence)).collect(Collectors.toList());
        businessAccountLicenceAssocRepo.save(licenceAssocs);
        logger.info("Created association between skipper account: " + account.getId() +
                " and licences: " + String.join(",", licences.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

        // Save new SkipperAccount - Language association
        List<Language> langs = languageRepo.findByIdIn(dto.getLanguages());
        List<BusinessAccountLanguageAssoc> langAssocs = langs.stream().map(lang -> new BusinessAccountLanguageAssoc(account, lang)).collect(Collectors.toList());
        businessAccountLanguageAssocRepo.save(langAssocs);
        logger.info("Created association between skipper account: " + account.getId() +
                " and languages: " + String.join(",", langs.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		// Save new SkipperAccount - WorkingArea association
		List<WorkingArea> workingAreas = workingAreaRepo.findByIdIn(dto.getWorkingAreas());
		List<BusinessAccountWorkingAreaAssoc> workingAreaAssocs = workingAreas.stream().map(workingArea -> new BusinessAccountWorkingAreaAssoc(account, workingArea)).collect(Collectors.toList());
		businessAccountWorkingAreaAssocRepo.save(workingAreaAssocs);
		logger.info("Created association between skipper account: " + account.getId() +
				" and working areas: " + String.join(",", workingAreas.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		// Save new SkipperAccount - Character association
		List<Character> characters = characterRepo.findByIdIn(dto.getCharacters());
		List<BusinessAccountCharacterAssoc> characterAssocs = characters.stream().map(character -> new BusinessAccountCharacterAssoc(account, character)).collect(Collectors.toList());
		businessAccountCharacterAssocRepo.save(characterAssocs);
		logger.info("Created association between skipper account: " + account.getId() +
				" and characters: " + String.join(",", characters.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

        // Return new SkipperAccount
        return account;
    }
}
