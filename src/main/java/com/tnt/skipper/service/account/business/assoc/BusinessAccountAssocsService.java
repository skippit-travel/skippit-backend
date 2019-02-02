package com.tnt.skipper.service.account.business.assoc;

import com.tnt.skipper.dto.account.business.EditBusinessAccountDto;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.account.business.assoc.*;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.repository.account.business.assoc.*;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.repository.location.WorkingAreaRepository;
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
@Service(BusinessAccountAssocsService.SPRING_KEY)
public class BusinessAccountAssocsService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.assoc.BusinessAccountAssocsService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	private LicenceRepository licenceRepo;
	private LanguageRepository languageRepo;
	private CharacterRepository characterRepo;
	private WorkingAreaRepository workingAreaRepo;
	private BusinessAccountTypeAssocRepository businessAccountTypeAssocRepo;
	private BusinessAccountLicenceAssocRepository businessAccountLicenceAssocRepo;
	private BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo;
	private BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo;
	private BusinessAccountWorkingAreaAssocRepository businessAccountWorkingAreaAssocRepo;

	/**
	 * Constructor
	 *
	 * @param licenceRepo
	 * @param languageRepo
	 * @param characterRepo
	 * @param workingAreaRepo
	 * @param businessAccountTypeAssocRepo
	 * @param businessAccountLicenceAssocRepo
	 * @param businessAccountLanguageAssocRepo
	 * @param businessAccountCharacterAssocRepo
	 * @param businessAccountWorkingAreaAssocRepo
	 */
	@Autowired
	public BusinessAccountAssocsService(
			LicenceRepository licenceRepo,
			LanguageRepository languageRepo,
			CharacterRepository characterRepo,
			WorkingAreaRepository workingAreaRepo,
			BusinessAccountTypeAssocRepository businessAccountTypeAssocRepo,
			BusinessAccountLicenceAssocRepository businessAccountLicenceAssocRepo,
			BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo,
			BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo,
			BusinessAccountWorkingAreaAssocRepository businessAccountWorkingAreaAssocRepo) {
		this.licenceRepo = licenceRepo;
		this.languageRepo = languageRepo;
		this.characterRepo = characterRepo;
		this.workingAreaRepo = workingAreaRepo;
		this.businessAccountTypeAssocRepo = businessAccountTypeAssocRepo;
		this.businessAccountLicenceAssocRepo = businessAccountLicenceAssocRepo;
		this.businessAccountLanguageAssocRepo = businessAccountLanguageAssocRepo;
		this.businessAccountCharacterAssocRepo = businessAccountCharacterAssocRepo;
		this.businessAccountWorkingAreaAssocRepo = businessAccountWorkingAreaAssocRepo;
	}

	/**
	 * Create new BusinessAccountTypeAssocs
	 * Create new BusinessAccountLicenceAssocs
	 * Create new BusinessAccountLanguageAssocs
	 * Create new BusinessAccountWorkingAreaAssocs
	 * Create new BusinessAccountCharacterAssocs
	 *
	 * @param account
	 * @param dto
	 */
	public void createAssociations(BusinessAccount account, EditBusinessAccountDto dto) {
		createTypeAssociations(account, dto.getTypes());
		createLicenceAssociations(account, dto.getLicences());
		createLanguageAssociations(account, dto.getLanguages());
		createWorkingAreaAssociations(account, dto.getWorkingAreas());
		createCharacterAssociations(account, dto.getCharacters());
	}

	/**
	 * Update new BusinessAccountTypeAssocs
	 * Update BusinessAccountLicenceAssocs
	 * Update BusinessAccountLanguageAssocs
	 * Update BusinessAccountWorkingAreaAssocs
	 * Update BusinessAccountCharacterAssocs
	 *
	 * @param account
	 * @param dto
	 */
	public void updateAssociations(BusinessAccount account, EditBusinessAccountDto dto) {
		updateTypeAssociations(account, dto.getTypes());
		updateLicenceAssociations(account, dto.getLicences());
		updateLanguageAssociations(account, dto.getLanguages());
		updateWorkingAreaAssociations(account, dto.getWorkingAreas());
		updateCharactersAssociations(account, dto.getCharacters());
	}

	/**
	 * Save new BusinessAccount - BusinessAccountType associations
	 * @param account
	 * @param types
	 */
	public void createTypeAssociations(BusinessAccount account, List<BusinessAccountType> types) {
		List<BusinessAccountTypeAssoc> typeAssocs = types.stream().map(type -> new BusinessAccountTypeAssoc(account, type)).collect(Collectors.toList());
		businessAccountTypeAssocRepo.saveAll(typeAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and types: " + types.stream().map(Object::toString).collect(Collectors.joining(",")));
	}

	/**
	 * Save new BusinessAccount - Licence association
	 * @param account
	 * @param licenceIds
	 */
	public void createLicenceAssociations(BusinessAccount account, List<Long> licenceIds) {
		List<Licence> licences = licenceRepo.findByIdIn(licenceIds);
		List<BusinessAccountLicenceAssoc> licenceAssocs = licences.stream().map(licence -> new BusinessAccountLicenceAssoc(account, licence)).collect(Collectors.toList());
		businessAccountLicenceAssocRepo.saveAll(licenceAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and licences: " + String.join(",", licences.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));
	}

	/**
	 * Save new BusinessAccount - Language association
	 * @param account
	 * @param langIds
	 */
	public void createLanguageAssociations(BusinessAccount account, List<Long> langIds) {
		List<Language> langs = languageRepo.findByIdIn(langIds);
		List<BusinessAccountLanguageAssoc> langAssocs = langs.stream().map(lang -> new BusinessAccountLanguageAssoc(account, lang)).collect(Collectors.toList());
		businessAccountLanguageAssocRepo.saveAll(langAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and languages: " + String.join(",", langs.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));
	}

	/**
	 * Save new BusinessAccount - WorkingArea association
	 * @param account
	 * @param workingAreaIds
	 */
	public void createWorkingAreaAssociations(BusinessAccount account, List<Long> workingAreaIds) {
		List<WorkingArea> workingAreas = workingAreaRepo.findByIdIn(workingAreaIds);
		List<BusinessAccountWorkingAreaAssoc> workingAreaAssocs = workingAreas.stream().map(workingArea -> new BusinessAccountWorkingAreaAssoc(account, workingArea)).collect(Collectors.toList());
		businessAccountWorkingAreaAssocRepo.saveAll(workingAreaAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and working areas: " + String.join(",", workingAreas.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));
	}

	/**
	 * Save new BusinessAccount - Character association
	 * @param account
	 * @param characterIds
	 */
	public void createCharacterAssociations(BusinessAccount account, List<Long> characterIds) {
		List<Character> characters = characterRepo.findByIdIn(characterIds);
		List<BusinessAccountCharacterAssoc> characterAssocs = characters.stream().map(character -> new BusinessAccountCharacterAssoc(account, character)).collect(Collectors.toList());
		businessAccountCharacterAssocRepo.saveAll(characterAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and characters: " + String.join(",", characters.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));
	}

	/**
	 * Update BusinessAccount - BusinessAccountType associations
	 * @param account
	 * @param types
	 */
	public void updateTypeAssociations(BusinessAccount account, List<BusinessAccountType> types) {
		List<BusinessAccountTypeAssoc> typeAssocs = businessAccountTypeAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		// Delete the old associations
		List<Long> toDelete = typeAssocs
				.stream()
				.filter(assoc -> !types.contains(assoc.getType()))
				.map(BaseModel::getId)
				.collect(Collectors.toList());
		if ( !toDelete.isEmpty() ) {
			businessAccountTypeAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<BusinessAccountType> toCreate = types
				.stream()
				.filter(type -> !typeAssocs.stream().map(BusinessAccountTypeAssoc::getType).collect(Collectors.toList()).contains(type))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createTypeAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - Licence association
	 * @param account
	 * @param licenceIds
	 */
	public void updateLicenceAssociations(BusinessAccount account, List<Long> licenceIds) {
		List<BusinessAccountLicenceAssoc> licenceAssocs = businessAccountLicenceAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		// Delete the old associations
		List<Long> toDelete = licenceAssocs
				.stream()
				.filter(assoc -> !licenceIds.contains(assoc.getLicence().getId()))
				.map(BaseModel::getId)
				.collect(Collectors.toList());
		if ( !toDelete.isEmpty() ) {
			businessAccountLicenceAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = licenceIds
				.stream()
				.filter(licence -> !licenceAssocs.stream().map(BusinessAccountLicenceAssoc::getLicence).map(BaseModel::getId).collect(Collectors.toList()).contains(licence))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createLicenceAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - Language association
	 * @param account
	 * @param langIds
	 */
	public void updateLanguageAssociations(BusinessAccount account, List<Long> langIds) {
		List<BusinessAccountLanguageAssoc> langAssocs = businessAccountLanguageAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		// Delete the old associations
		List<Long> toDelete = langAssocs
				.stream()
				.filter(assoc -> !langIds.contains(assoc.getLanguage().getId()))
				.map(BaseModel::getId)
				.collect(Collectors.toList());
		if ( !toDelete.isEmpty() ) {
			businessAccountLanguageAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = langIds
				.stream()
				.filter(lang -> !langAssocs.stream().map(BusinessAccountLanguageAssoc::getLanguage).map(BaseModel::getId).collect(Collectors.toList()).contains(lang))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createLanguageAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - WorkingArea association
	 * @param account
	 * @param workingAreaIds
	 */
	public void updateWorkingAreaAssociations(BusinessAccount account, List<Long> workingAreaIds) {
		List<BusinessAccountWorkingAreaAssoc> workingAreaAssocs = businessAccountWorkingAreaAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		// Delete the old associations
		List<Long> toDelete = workingAreaAssocs
				.stream()
				.filter(assoc -> !workingAreaIds.contains(assoc.getWorkingArea().getId()))
				.map(BaseModel::getId)
				.collect(Collectors.toList());
		if ( !toDelete.isEmpty() ) {
			businessAccountWorkingAreaAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = workingAreaIds
				.stream()
				.filter(workingArea -> !workingAreaAssocs.stream().map(BusinessAccountWorkingAreaAssoc::getWorkingArea).map(BaseModel::getId).collect(Collectors.toList()).contains(workingArea))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createWorkingAreaAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - Character association
	 * @param account
	 * @param characterIds
	 */
	public void updateCharactersAssociations(BusinessAccount account, List<Long> characterIds) {
		List<BusinessAccountCharacterAssoc> characterAssocs = businessAccountCharacterAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		// Delete the old associations
		List<Long> toDelete = characterAssocs
				.stream()
				.filter(assoc -> !characterIds.contains(assoc.getCharacter().getId()))
				.map(BaseModel::getId)
				.collect(Collectors.toList());
		if ( !toDelete.isEmpty() ) {
			businessAccountCharacterAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = characterIds
				.stream()
				.filter(character -> !characterAssocs.stream().map(BusinessAccountCharacterAssoc::getCharacter).map(BaseModel::getId).collect(Collectors.toList()).contains(character))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createCharacterAssociations(account, toCreate);
		}
	}

	/**
	 * Delete old associations
	 *
	 * @param account
	 */
	public void deleteAssociations(Long account) {
		businessAccountTypeAssocRepo.markDeleteByAccountId(account);
		businessAccountLicenceAssocRepo.markDeleteByAccountId(account);
		businessAccountLanguageAssocRepo.markDeleteByAccountId(account);
		businessAccountCharacterAssocRepo.markDeleteByAccountId(account);
		businessAccountWorkingAreaAssocRepo.markDeleteByAccountId(account);
	}
}
