package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountLanguageAssoc;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountWorkingAreaAssoc;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountCharacterAssoc;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.repository.account.business.BusinessAccountRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountLanguageAssocRepository;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountWorkingAreaAssocRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
import com.tnt.skipper.repository.account.business.assoc.BusinessAccountCharacterAssocRepository;
import com.tnt.skipper.repository.tag.CharacterRepository;
import com.tnt.skipper.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 * @param <T>
 * @param <R>
 */
public abstract class BusinessAccountService<T extends BusinessAccount, R extends BusinessAccountRepository<T>> extends AbstractService<T, R> {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	private LanguageRepository languageRepo;
	private CharacterRepository characterRepo;
	private WorkingAreaRepository workingAreaRepo;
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
	 * @param businessAccountLanguageAssocRepo
	 * @param businessAccountCharacterAssocRepo
	 * @param businessAccountWorkingAreaAssocRepo
	 */
	@Autowired
	public BusinessAccountService(
			BusinessAccountRepository repo,
			LanguageRepository languageRepo,
			CharacterRepository characterRepo,
			WorkingAreaRepository workingAreaRepo,
			BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo,
			BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo,
			BusinessAccountWorkingAreaAssocRepository businessAccountWorkingAreaAssocRepo) {
		super((R) repo);
		this.languageRepo = languageRepo;
		this.characterRepo = characterRepo;
		this.workingAreaRepo = workingAreaRepo;
		this.businessAccountLanguageAssocRepo = businessAccountLanguageAssocRepo;
		this.businessAccountCharacterAssocRepo = businessAccountCharacterAssocRepo;
		this.businessAccountWorkingAreaAssocRepo = businessAccountWorkingAreaAssocRepo;
	}

	/**
	 * Create associations with Languages, Characters and WorkingAreas
	 *
	 * @param account
	 * @param dto
	 */
	public <L extends BusinessAccountDto> void createAssociations(BusinessAccount account, L dto) {

		// Save new SkipperAccount - Language association
		List<Language> langs = languageRepo.findByIdIn(dto.getLanguages());
		List<BusinessAccountLanguageAssoc> langAssocs = langs.stream().map(lang -> new BusinessAccountLanguageAssoc(account, lang)).collect(Collectors.toList());
		businessAccountLanguageAssocRepo.save(langAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and languages: " + String.join(",", langs.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		// Save new SkipperAccount - WorkingArea association
		List<WorkingArea> workingAreas = workingAreaRepo.findByIdIn(dto.getWorkingAreas());
		List<BusinessAccountWorkingAreaAssoc> workingAreaAssocs = workingAreas.stream().map(workingArea -> new BusinessAccountWorkingAreaAssoc(account, workingArea)).collect(Collectors.toList());
		businessAccountWorkingAreaAssocRepo.save(workingAreaAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and working areas: " + String.join(",", workingAreas.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));

		// Save new SkipperAccount - Character association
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
