package com.tnt.skipper.service.initialize;

import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.role.UserRoleAssoc;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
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
@ConditionalOnProperty(prefix = "skippit", name = "initialize.database", havingValue = "true")
public class InitializeDatabase {

	private final RoleService roleService;
	private final UserService userService;
	private final LicenceService licenceService;
	private final LanguageService languageService;
	private final CharacterService characterService;
	private final UserDetailsService userDetailsService;
	private final UserRoleAssocService userRoleAssocService;

	/**
	 *
	 * @param roleService RoleService
	 * @param userService UserService
	 * @param licenceService LicenceService
	 * @param languageService LanguageService
	 * @param characterService CharacterService
	 * @param userDetailsService UserDetailsService
	 * @param userRoleAssocService UserRoleAssocService
	 */
	@Autowired
	public InitializeDatabase(
			RoleService roleService,
			UserService userService,
			LicenceService licenceService,
			LanguageService languageService,
			CharacterService characterService,
			UserDetailsService userDetailsService,
			UserRoleAssocService userRoleAssocService
	) {
		this.roleService = roleService;
		this.userService = userService;
		this.licenceService = licenceService;
		this.languageService = languageService;
		this.characterService = characterService;
		this.userDetailsService = userDetailsService;
		this.userRoleAssocService = userRoleAssocService;

		this.initializeRoles();
		this.initializeLang();
		this.initializeLicence();
		this.initializeCharacter();
		this.initializeAdminUsers();
	}

	private void initializeRoles() {
		Role admin = new Role(1L, "role.admin", "Admin");
		Role business = new Role(2L, "role.business.account", "Business Account");
		Role user = new Role(2L, "role.user", "User");
		roleService.save(Arrays.asList(admin, business, user));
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
		UserDetails adminDetails = new UserDetails(1L, "Thanos", "Tourikas");
		User admin = new User(1L, "thanos.tourik@gmail.com", "{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2", LocalDate.now(), adminDetails);

		UserRoleAssoc userRole = new UserRoleAssoc();
		userRole.setRole(roleService.findOne(1L));
		userRole.setUser(admin);

		userDetailsService.save(adminDetails);
		userService.save(admin);
		userRoleAssocService.save(userRole);
	}
}
