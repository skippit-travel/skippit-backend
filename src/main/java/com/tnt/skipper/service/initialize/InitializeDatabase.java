package com.tnt.skipper.service.initialize;

import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.role.PermissionEnum;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.role.RolePermissionAssoc;
import com.tnt.skipper.model.role.UserRoleAssoc;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.repository.role.RolePermissionRepository;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.role.UserRoleAssocService;
import com.tnt.skipper.service.tag.CharacterService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;

@Service
@ConditionalOnProperty(prefix = "skippit", name = "database.initialize", havingValue = "true")
public class InitializeDatabase {

	private final RoleService roleService;
	private final UserService userService;
	private final LicenceService licenceService;
	private final LanguageService languageService;
	private final CharacterService characterService;
	private final UserDetailsService userDetailsService;
	private final UserRoleAssocService userRoleAssocService;
	private final RolePermissionRepository rolePermissionRepository;

	/**
	 *
	 * @param roleService RoleService
	 * @param userService UserService
	 * @param licenceService LicenceService
	 * @param languageService LanguageService
	 * @param characterService CharacterService
	 * @param userDetailsService UserDetailsService
	 * @param userRoleAssocService UserRoleAssocService
	 * @param rolePermissionRepository RolePermissionRepository
	 */
	@Autowired
	public InitializeDatabase(
			RoleService roleService,
			UserService userService,
			LicenceService licenceService,
			LanguageService languageService,
			CharacterService characterService,
			UserDetailsService userDetailsService,
			UserRoleAssocService userRoleAssocService,
			RolePermissionRepository rolePermissionRepository
	) {
		this.roleService = roleService;
		this.userService = userService;
		this.licenceService = licenceService;
		this.languageService = languageService;
		this.characterService = characterService;
		this.userDetailsService = userDetailsService;
		this.userRoleAssocService = userRoleAssocService;
		this.rolePermissionRepository = rolePermissionRepository;

		this.initializeRoles();
		this.initializeLang();
		this.initializeLicence();
		this.initializeCharacter();
		this.initializeAdminUsers();
	}

	private void initializeRoles() {
		Role admin = new Role(1L, "role.admin", "Admin");
		Role business = new Role(2L, "role.business.account", "Business Account");
		Role user = new Role(3L, "role.user", "User");
		roleService.save(Arrays.asList(admin, business, user));

		RolePermissionAssoc adminAssoc = new RolePermissionAssoc(admin, PermissionEnum.ADMIN_AUTHORITY);
		RolePermissionAssoc businessAssoc = new RolePermissionAssoc(business, PermissionEnum.BUSINESS_AUTHORITY);
		RolePermissionAssoc userAssoc = new RolePermissionAssoc(user, PermissionEnum.USER_AUTHORITY);
		rolePermissionRepository.saveAll(Arrays.asList(
				adminAssoc,
				businessAssoc,
				userAssoc
		));
	}

	private void initializeLang() {
		Language english = new Language(1L, "lang.english", "English", "EN");
		Language greek = new Language(2L, "lang.greek", "Greek", "GR");
		languageService.save(Arrays.asList(english, greek));
	}

	private void initializeLicence() {
		Licence licence1 = new Licence(1L, "licence.licence1", "Licence 1");
		Licence licence2 = new Licence(2L, "licence.licence2", "Licence 2");
		Licence licence3 = new Licence(3L, "licence.licence3", "Licence 3");
		licenceService.save(Arrays.asList(licence1, licence2, licence3));
	}

	private void initializeWorkingArea() {
//		INSERT INTO public.skpr_working_area (id, active, code, descr, status) VALUES (1, true, 'area.ionian', 'Ιόνιο', 'ACTIVE');
//		INSERT INTO public.skpr_working_area (id, active, code, descr, status) VALUES (5, true, 'area.dodecanese', 'Δωδεκάνησα', 'ACTIVE');
//		INSERT INTO public.skpr_working_area (id, active, code, descr, status) VALUES (3, true, 'area.cyclades', 'Κυκλάδες', 'ACTIVE');
//		INSERT INTO public.skpr_working_area (id, active, code, descr, status) VALUES (6, true, 'area.all.greece', 'Όλη την Ελλάδα', 'ACTIVE');
//		INSERT INTO public.skpr_working_area (id, active, code, descr, status) VALUES (2, true, 'area.saronic', 'Σαρωνικός', 'ACTIVE');
//		INSERT INTO public.skpr_working_area (id, active, code, descr, status) VALUES (4, true, 'area.sporades', 'Σποράδες', 'ACTIVE');
	}

	private void initializeCharacter() {
		Character party = new Character(1L, "char.party", "Party");
		Character relax = new Character(2L, "char.relax", "Relax");
		characterService.save(Arrays.asList(party, relax));
	}

	private void initializeAdminUsers() {
		String password = "{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2";

		Role admin = roleService.findOne(1L);
		Role business = roleService.findOne(2L);
		Role user = roleService.findOne(3L);

		UserDetails thanosAdminDetails = new UserDetails(1L, "Thanos", "Tourikas");
		UserDetails thanosBusinessDetails = new UserDetails(2L, "Thanos", "Tourikas");
		UserDetails thanosUserDetails = new UserDetails(3L, "Thanos", "Tourikas");

		UserDetails billAdminDetails = new UserDetails(4L, "Vasilis", "Kortsimelidis");
		UserDetails billBusinessDetails = new UserDetails(5L, "Vasilis", "Kortsimelidis");
		UserDetails billUserDetails = new UserDetails(6L, "Vasilis", "Kortsimelidis");

		User thanosAdmin = new User(1L, "thanos.tourik@gmail.com", password, LocalDate.now(), thanosAdminDetails);
		User thanosBusiness = new User(2L, "thanos.tourik+business@gmail.com", password, LocalDate.now(), thanosBusinessDetails);
		User thanosUser = new User(3L, "thanos.tourik+user@gmail.com", password, LocalDate.now(), thanosUserDetails);

		User billAdmin = new User(4L, "vaskort@gmail.com", password, LocalDate.now(), billAdminDetails);
		User billBusiness = new User(5L, "vaskort+business@gmail.com", password, LocalDate.now(), billBusinessDetails);
		User billUser = new User(6L, "vaskort+user@gmail.com", password, LocalDate.now(), billUserDetails);

		UserRoleAssoc thanosAdminAssoc = new UserRoleAssoc(thanosAdmin, admin);
		UserRoleAssoc thanosBusinessAssoc = new UserRoleAssoc(thanosBusiness, business);
		UserRoleAssoc thanosUserAssoc = new UserRoleAssoc(thanosUser, user);

		UserRoleAssoc billAdminAssoc = new UserRoleAssoc(billAdmin, admin);
		UserRoleAssoc billBusinessAssoc = new UserRoleAssoc(billBusiness, business);
		UserRoleAssoc billUserAssoc = new UserRoleAssoc(billUser, user);

		userDetailsService.save(Arrays.asList(
				thanosAdminDetails,
				thanosBusinessDetails,
				thanosUserDetails,
				billAdminDetails,
				billBusinessDetails,
				billUserDetails
		));
		userService.save(Arrays.asList(
				thanosAdmin,
				thanosBusiness,
				thanosUser,
				billAdmin,
				billBusiness,
				billUser
		));
		userRoleAssocService.save(Arrays.asList(
				thanosAdminAssoc,
				thanosBusinessAssoc,
				thanosUserAssoc,
				billAdminAssoc,
				billBusinessAssoc,
				billUserAssoc
		));
	}
}
