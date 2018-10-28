package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.*;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.BusinessAccountRepository;
import com.tnt.skipper.repository.account.business.assoc.*;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
import com.tnt.skipper.repository.tag.CharacterRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.service.account.business.assoc.UserBusinessAccountAssocService;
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
@Service(BusinessAccountService.SPRING_KEY)
public class BusinessAccountService extends AbstractService<BusinessAccount, BusinessAccountRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.BusinessAccountService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	private LicenceRepository licenceRepo;
	private LanguageRepository languageRepo;
	private CharacterRepository characterRepo;
	private WorkingAreaRepository workingAreaRepo;
	private UserBusinessAccountAssocService userAccountAssocService;
	private BusinessAccountTypeAssocRepository businessAccountTypeAssocRepo;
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
	 * @param businessAccountTypeAssocRepo
	 * @param businessAccountLicenceAssocRepo
	 * @param businessAccountLanguageAssocRepo
	 * @param businessAccountCharacterAssocRepo
	 * @param businessAccountWorkingAreaAssocRepo
	 */
	@Autowired
	public BusinessAccountService(
			BusinessAccountRepository repo,
			LicenceRepository licenceRepo,
			LanguageRepository languageRepo,
			CharacterRepository characterRepo,
			WorkingAreaRepository workingAreaRepo,
			UserBusinessAccountAssocService userAccountAssocService,
			BusinessAccountTypeAssocRepository businessAccountTypeAssocRepo,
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
		this.businessAccountTypeAssocRepo = businessAccountTypeAssocRepo;
		this.businessAccountLicenceAssocRepo = businessAccountLicenceAssocRepo;
		this.businessAccountLanguageAssocRepo = businessAccountLanguageAssocRepo;
		this.businessAccountCharacterAssocRepo = businessAccountCharacterAssocRepo;
		this.businessAccountWorkingAreaAssocRepo = businessAccountWorkingAreaAssocRepo;
	}


	/**
	 * Create new BusinessAccount with associations
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	public BusinessAccount createAccount(User user, BusinessAccountDto dto) {

		// Save new BusinessAccount
		BusinessAccount account = save(new BusinessAccount(dto));
		logger.info("Created skipper account with id: " + account.getId());

		// Save new User - Skipper association
		UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
		userAccountAssocService.save(ubaAssoc);
		logger.info("Created association between user: " + user.getId() + " and skipper account: " + account.getId() + " with assoc id: " + ubaAssoc.getId());

		// Create associations with Licences, Languages, Characters and WorkingAreas
		createAssociations(account, dto);

		// Return new BusinessAccount
		return account;
	}

	/**
	 * Update account values and associations
	 *
	 * @param user
	 * @param dto
	 */
	public void updateAccount(User user, BusinessAccountDto dto) {

		// Get the account by id and copy values from dto
		BusinessAccount account = findOne(dto.getId());
		account.fromDto(dto);
		save(account);

		// Create new associations
		createAssociations(account, dto);
	}

	/**
	 * Create new BusinessAccountTypeAssoc
	 * Create new BusinessAccountLicenceAssoc
	 * Create new BusinessAccountLanguageAssocs
	 * Create new BusinessAccountWorkingAreaAssocs
	 * Create new BusinessAccountCharacterAssocs
	 *
	 * @param account
	 * @param dto
	 */
	public <L extends BusinessAccountDto> void createAssociations(BusinessAccount account, BusinessAccountDto dto) {

		// Save new BusinessAccount - BusinessAccountType associations
		List<BusinessAccountTypeAssoc> typeAssocs = dto.getTypes().stream().map(type -> new BusinessAccountTypeAssoc(account, type)).collect(Collectors.toList());
		businessAccountTypeAssocRepo.save(typeAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and types: " + dto.getTypes().stream().map(Object::toString).collect(Collectors.joining(",")));

		// Save new BusinessAccount - Licence association
		List<Licence> licences = licenceRepo.findByIdIn(((BusinessAccountDto) dto).getLicences());
		List<BusinessAccountLicenceAssoc> licenceAssocs = licences.stream().map(licence -> new BusinessAccountLicenceAssoc(account, licence)).collect(Collectors.toList());
		businessAccountLicenceAssocRepo.save(licenceAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and licences: " + String.join(",", licences.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		// Save new BusinessAccount - Language association
		List<Language> langs = languageRepo.findByIdIn(dto.getLanguages());
		List<BusinessAccountLanguageAssoc> langAssocs = langs.stream().map(lang -> new BusinessAccountLanguageAssoc(account, lang)).collect(Collectors.toList());
		businessAccountLanguageAssocRepo.save(langAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and languages: " + String.join(",", langs.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		// Save new BusinessAccount - WorkingArea association
		List<WorkingArea> workingAreas = workingAreaRepo.findByIdIn(dto.getWorkingAreas());
		List<BusinessAccountWorkingAreaAssoc> workingAreaAssocs = workingAreas.stream().map(workingArea -> new BusinessAccountWorkingAreaAssoc(account, workingArea)).collect(Collectors.toList());
		businessAccountWorkingAreaAssocRepo.save(workingAreaAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and working areas: " + String.join(",", workingAreas.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		// Save new BusinessAccount - Character association
		List<Character> characters = characterRepo.findByIdIn(dto.getCharacters());
		List<BusinessAccountCharacterAssoc> characterAssocs = characters.stream().map(character -> new BusinessAccountCharacterAssoc(account, character)).collect(Collectors.toList());
		businessAccountCharacterAssocRepo.save(characterAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and characters: " + String.join(",", characters.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));
	}

	/**
	 * Delete old associations
	 *
	 * @param account
	 */
	public void deleteAssociations(BusinessAccount account) {
		businessAccountLanguageAssocRepo.markDeleteByAccountId(account.getId());
		businessAccountCharacterAssocRepo.markDeleteByAccountId(account.getId());
		businessAccountWorkingAreaAssocRepo.markDeleteByAccountId(account.getId());
	}
}
