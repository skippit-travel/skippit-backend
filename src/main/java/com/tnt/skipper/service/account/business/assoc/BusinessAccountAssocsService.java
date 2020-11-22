package com.tnt.skipper.service.account.business.assoc;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.account.business.assoc.*;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.repository.account.business.assoc.*;
import com.tnt.skipper.repository.area.AreaGroupRepository;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.repository.tag.CharacterRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(BusinessAccountAssocsService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class BusinessAccountAssocsService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.assoc.BusinessAccountAssocsService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	private LicenceRepository licenceRepo;
	private LanguageRepository languageRepo;
	private CharacterRepository characterRepo;
	private AreaGroupRepository areaGroupRepo;
	private BusinessAccountTypeAssocRepository businessAccountTypeAssocRepo;
	private BusinessAccountLicenceAssocRepository businessAccountLicenceAssocRepo;
	private BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo;
	private BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo;
	private BusinessAccountAreaGroupAssocRepository businessAccountAreaGroupAssocRepo;

	/**
	 * Constructor
	 *
	 * @param licenceRepo
	 * @param languageRepo
	 * @param characterRepo
	 * @param businessAccountTypeAssocRepo
	 * @param businessAccountLicenceAssocRepo
	 * @param businessAccountLanguageAssocRepo
	 * @param businessAccountCharacterAssocRepo
	 */
	@Autowired
	public BusinessAccountAssocsService(
			LicenceRepository licenceRepo,
			LanguageRepository languageRepo,
			CharacterRepository characterRepo,
			AreaGroupRepository areaGroupRepo,
			BusinessAccountTypeAssocRepository businessAccountTypeAssocRepo,
			BusinessAccountLicenceAssocRepository businessAccountLicenceAssocRepo,
			BusinessAccountLanguageAssocRepository businessAccountLanguageAssocRepo,
			BusinessAccountCharacterAssocRepository businessAccountCharacterAssocRepo,
			BusinessAccountAreaGroupAssocRepository businessAccountAreaGroupAssocRepo) {
		this.licenceRepo = licenceRepo;
		this.languageRepo = languageRepo;
		this.characterRepo = characterRepo;
		this.areaGroupRepo = areaGroupRepo;
		this.businessAccountTypeAssocRepo = businessAccountTypeAssocRepo;
		this.businessAccountLicenceAssocRepo = businessAccountLicenceAssocRepo;
		this.businessAccountLanguageAssocRepo = businessAccountLanguageAssocRepo;
		this.businessAccountCharacterAssocRepo = businessAccountCharacterAssocRepo;
		this.businessAccountAreaGroupAssocRepo = businessAccountAreaGroupAssocRepo;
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
	 * Save new BusinessAccount - AreaGroup association
	 * @param account
	 * @param areaGroupIds
	 */
	public void createAreaGroupAssociations(BusinessAccount account, List<Long> areaGroupIds) {
		List<AreaGroup> areaGroups = areaGroupRepo.findByIdIn(areaGroupIds);
		List<BusinessAccountAreaGroupAssoc> workingAreaAssocs = areaGroups.stream().map(areaGroup -> new BusinessAccountAreaGroupAssoc(account, areaGroup)).collect(Collectors.toList());
		businessAccountAreaGroupAssocRepo.saveAll(workingAreaAssocs);
		logger.info("Created association between account: " + account.getId() +
				" and working areas: " + String.join(",", areaGroups.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList())));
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
	 * @param licences
	 */
	public void updateLicenceAssociations(BusinessAccount account, List<Licence> licences) {
		List<BusinessAccountLicenceAssoc> licenceAssocs = businessAccountLicenceAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		List<Long> licenceIds = licences
				.stream()
				.map(BaseModel::getId)
				.collect(Collectors.toList());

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
	 * @param languages
	 */
	public void updateLanguageAssociations(BusinessAccount account, List<Language> languages) {
		List<BusinessAccountLanguageAssoc> langAssocs = businessAccountLanguageAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		List<Long> langIds = languages
				.stream()
				.map(BaseModel::getId)
				.collect(Collectors.toList());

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
	 * Update BusinessAccount - AreaGroup association
	 * @param account
	 * @param areaGroups
	 */
	public void updateAreaGroupAssociations(BusinessAccount account, List<AreaGroupDto> areaGroups) {
		List<BusinessAccountAreaGroupAssoc> areaGroupAssocs = businessAccountAreaGroupAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		List<Long> areaGroupIds = areaGroups
				.stream()
				.map(BaseModelDto::getId)
				.collect(Collectors.toList());

		// Delete the old associations
		List<Long> toDelete = areaGroupAssocs
				.stream()
				.filter(assoc -> !areaGroupIds.contains(assoc.getAreaGroup().getId()))
				.map(BaseModel::getId)
				.collect(Collectors.toList());
		if ( !toDelete.isEmpty() ) {
			businessAccountAreaGroupAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = areaGroupIds
				.stream()
				.filter(areaGroup -> !areaGroupAssocs.stream().map(BusinessAccountAreaGroupAssoc::getAreaGroup).map(BaseModel::getId).collect(Collectors.toList()).contains(areaGroup))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createAreaGroupAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - Character association
	 * @param account
	 * @param characters
	 */
	public void updateCharactersAssociations(BusinessAccount account, List<Character> characters) {
		List<BusinessAccountCharacterAssoc> characterAssocs = businessAccountCharacterAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		List<Long> characterIds = characters
				.stream()
				.map(BaseModel::getId)
				.collect(Collectors.toList());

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
	}
}
