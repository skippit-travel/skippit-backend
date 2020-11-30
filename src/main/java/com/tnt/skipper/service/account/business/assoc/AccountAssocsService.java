package com.tnt.skipper.service.account.business.assoc;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.account.business.Account;
import com.tnt.skipper.model.account.business.AccountType;
import com.tnt.skipper.model.account.business.assoc.AccountAreaGroupAssoc;
import com.tnt.skipper.model.account.business.assoc.AccountLanguageAssoc;
import com.tnt.skipper.model.account.business.assoc.AccountLicenceAssoc;
import com.tnt.skipper.model.account.business.assoc.AccountTypeAssoc;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.repository.account.business.assoc.AccountAreaGroupAssocRepository;
import com.tnt.skipper.repository.account.business.assoc.AccountLanguageAssocRepository;
import com.tnt.skipper.repository.account.business.assoc.AccountLicenceAssocRepository;
import com.tnt.skipper.repository.account.business.assoc.AccountTypeAssocRepository;
import com.tnt.skipper.repository.area.AreaGroupRepository;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.repository.licence.LicenceRepository;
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
@Service(AccountAssocsService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class AccountAssocsService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.assoc.AccountAssocsService";

	private final Logger logger = LoggerFactory.getLogger(AccountAssocsService.class);

	private final LicenceRepository licenceRepo;
	private final LanguageRepository languageRepo;
	private final AreaGroupRepository areaGroupRepo;
	private final AccountTypeAssocRepository accountTypeAssocRepo;
	private final AccountLicenceAssocRepository accountLicenceAssocRepo;
	private final AccountLanguageAssocRepository accountLanguageAssocRepo;
	private final AccountAreaGroupAssocRepository accountAreaGroupAssocRepo;

	/**
	 * Constructor
	 *
	 * @param licenceRepo LicenceRepository
	 * @param languageRepo LanguageRepository
	 * @param areaGroupRepo AreaGroupRepository
	 * @param accountTypeAssocRepo AccountTypeAssocRepository
	 * @param accountLicenceAssocRepo AccountLicenceAssocRepository
	 * @param accountLanguageAssocRepo AccountLanguageAssocRepository
	 * @param accountAreaGroupAssocRepo AccountAreaGroupAssocRepository
	 */
	@Autowired
	public AccountAssocsService(
			LicenceRepository licenceRepo,
			LanguageRepository languageRepo,
			AreaGroupRepository areaGroupRepo,
			AccountTypeAssocRepository accountTypeAssocRepo,
			AccountLicenceAssocRepository accountLicenceAssocRepo,
			AccountLanguageAssocRepository accountLanguageAssocRepo,
			AccountAreaGroupAssocRepository accountAreaGroupAssocRepo
	) {
		this.licenceRepo = licenceRepo;
		this.languageRepo = languageRepo;
		this.areaGroupRepo = areaGroupRepo;
		this.accountTypeAssocRepo = accountTypeAssocRepo;
		this.accountLicenceAssocRepo = accountLicenceAssocRepo;
		this.accountLanguageAssocRepo = accountLanguageAssocRepo;
		this.accountAreaGroupAssocRepo = accountAreaGroupAssocRepo;
	}

	/**
	 * Save new BusinessAccount - BusinessAccountType associations
	 *
	 * @param account Account to be associated with {@param types}
	 * @param types Types to be associated with {@param account}
	 */
	public void createTypeAssociations(Account account, List<AccountType> types) {
		List<AccountTypeAssoc> typeAssocs = types.stream().map(type -> new AccountTypeAssoc(account, type)).collect(Collectors.toList());
		accountTypeAssocRepo.saveAll(typeAssocs);
		logger.info(
				"Created association between account: {} and types: {}",
				account.getId(),
				types.stream().map(Object::toString).collect(Collectors.joining(","))
		);
	}

	/**
	 * Save new BusinessAccount - Licence association
	 *
	 * @param account Account to be associated with {@param licenceIds}
	 * @param licenceIds Licence ids to be associated with {@param account}
	 */
	public void createLicenceAssociations(Account account, List<Long> licenceIds) {
		List<Licence> licences = licenceRepo.findByIdIn(licenceIds);
		List<AccountLicenceAssoc> licenceAssocs = licences.stream().map(licence -> new AccountLicenceAssoc(account, licence)).collect(Collectors.toList());
		accountLicenceAssocRepo.saveAll(licenceAssocs);
		logger.info(
				"Created association between account: {} and licences: {}",
				account.getId(),
				String.join(",", licences.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList()))
		);
	}

	/**
	 * Save new BusinessAccount - Language association
	 *
	 * @param account Account to be associated with {@param langIds}
	 * @param langIds Language ids to be associated with {@param account}
	 */
	public void createLanguageAssociations(Account account, List<Long> langIds) {
		List<Language> langs = languageRepo.findByIdIn(langIds);
		List<AccountLanguageAssoc> langAssocs = langs.stream().map(lang -> new AccountLanguageAssoc(account, lang)).collect(Collectors.toList());
		accountLanguageAssocRepo.saveAll(langAssocs);
		logger.info(
				"Created association between account: {} and languages: {}",
				account.getId(),
				String.join(",", langs.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList()))
		);
	}

	/**
	 * Save new BusinessAccount - AreaGroup association
	 *
	 * @param account Account to be associated with {@param areaGroupIds}
	 * @param areaGroupIds Area group ids to be associated with {@param account}
	 */
	public void createAreaGroupAssociations(Account account, List<Long> areaGroupIds) {
		List<AreaGroup> areaGroups = areaGroupRepo.findByIdIn(areaGroupIds);
		List<AccountAreaGroupAssoc> workingAreaAssocs = areaGroups.stream().map(areaGroup -> new AccountAreaGroupAssoc(account, areaGroup)).collect(Collectors.toList());
		accountAreaGroupAssocRepo.saveAll(workingAreaAssocs);
		logger.info(
				"Created association between account: {} and working areas: {}",
				account.getId(),
				String.join(",", areaGroups.stream().map(BaseModel::getId).map(Object::toString).collect(Collectors.toList()))
		);
	}

	/**
	 * Update BusinessAccount - BusinessAccountType associations
	 *
	 * @param account Account to be associated with {@param types}
	 * @param types Types to be associated with {@param account}
	 */
	public void updateTypeAssociations(Account account, List<AccountType> types) {
		List<AccountTypeAssoc> typeAssocs = accountTypeAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

		// Delete the old associations
		List<Long> toDelete = typeAssocs
				.stream()
				.filter(assoc -> !types.contains(assoc.getType()))
				.map(BaseModel::getId)
				.collect(Collectors.toList());
		if ( !toDelete.isEmpty() ) {
			accountTypeAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<AccountType> toCreate = types
				.stream()
				.filter(type -> !typeAssocs.stream().map(AccountTypeAssoc::getType).collect(Collectors.toList()).contains(type))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createTypeAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - Licence association
	 *
	 * @param account Account to be associated with {@param licences}
	 * @param licences Licences to be associated with {@param account}
	 */
	public void updateLicenceAssociations(Account account, List<Licence> licences) {
		List<AccountLicenceAssoc> licenceAssocs = accountLicenceAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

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
			accountLicenceAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = licenceIds
				.stream()
				.filter(licence -> !licenceAssocs.stream().map(AccountLicenceAssoc::getLicence).map(BaseModel::getId).collect(Collectors.toList()).contains(licence))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createLicenceAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - Language association
	 *
	 * @param account Account to be associated with {@param languages}
	 * @param languages Languages to be associated with {@param account}
	 */
	public void updateLanguageAssociations(Account account, List<Language> languages) {
		List<AccountLanguageAssoc> langAssocs = accountLanguageAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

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
			accountLanguageAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = langIds
				.stream()
				.filter(lang -> !langAssocs.stream().map(AccountLanguageAssoc::getLanguage).map(BaseModel::getId).collect(Collectors.toList()).contains(lang))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createLanguageAssociations(account, toCreate);
		}
	}

	/**
	 * Update BusinessAccount - AreaGroup association
	 *
	 * @param account Account to be associated with {@param areaGroups}
	 * @param areaGroups Area groups to be associated with {@param account}
	 */
	public void updateAreaGroupAssociations(Account account, List<AreaGroupDto> areaGroups) {
		List<AccountAreaGroupAssoc> areaGroupAssocs = accountAreaGroupAssocRepo.findAllByAccountIdAndStatus(account.getId(), Status.ACTIVE);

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
			accountAreaGroupAssocRepo.markDeleted(toDelete);
		}

		// Create the new associations
		List<Long> toCreate = areaGroupIds
				.stream()
				.filter(areaGroup -> !areaGroupAssocs.stream().map(AccountAreaGroupAssoc::getAreaGroup).map(BaseModel::getId).collect(Collectors.toList()).contains(areaGroup))
				.collect(Collectors.toList());
		if ( !toCreate.isEmpty() ) {
			createAreaGroupAssociations(account, toCreate);
		}
	}

	/**
	 * Delete old associations
	 *
	 * @param account Account for which to delete associations
	 */
	public void deleteAssociations(Long account) {
		accountTypeAssocRepo.markDeleteByAccountId(account);
		accountLicenceAssocRepo.markDeleteByAccountId(account);
		accountLanguageAssocRepo.markDeleteByAccountId(account);
		accountAreaGroupAssocRepo.markDeleteByAccountId(account);
	}
}
