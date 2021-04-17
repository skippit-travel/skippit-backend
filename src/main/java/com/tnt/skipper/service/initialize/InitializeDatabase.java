package com.tnt.skipper.service.initialize;

import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.model.email.EmailTemplate;
import com.tnt.skipper.model.email.EmailTranslation;
import com.tnt.skipper.model.general.Tag;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.role.PermissionEnum;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.area.AreaGroupService;
import com.tnt.skipper.service.area.AreaService;
import com.tnt.skipper.service.email.EmailTemplateService;
import com.tnt.skipper.service.general.TagService;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(propagation= Propagation.REQUIRED)
@ConditionalOnProperty(prefix = "skippit", name = "database.initialize", havingValue = "true")
public class InitializeDatabase {

	private final TagService tagService;
	private final RoleService roleService;
	private final UserService userService;
	private final AreaService areaService;
	private final LicenceService licenceService;
	private final LanguageService languageService;
	private final AreaGroupService areaGroupService;
	private final EmailTemplateService emailTemplateService;
	private final UserDetailsService userDetailsService;

	/**
	 *
	 * @param tagService TagService
	 * @param roleService RoleService
	 * @param userService UserService
	 * @param areaService AreaService
	 * @param licenceService LicenceService
	 * @param languageService LanguageService
	 * @param areaGroupService AreaGroupService
	 * @param emailTemplateService EmailTemplateService
	 * @param userDetailsService UserDetailsService
	 */
	@Autowired
	public InitializeDatabase(
			TagService tagService,
			RoleService roleService,
			UserService userService,
			AreaService areaService,
			LicenceService licenceService,
			LanguageService languageService,
			AreaGroupService areaGroupService,
			EmailTemplateService emailTemplateService,
			UserDetailsService userDetailsService
	) {
		this.tagService = tagService;
		this.roleService = roleService;
		this.userService = userService;
		this.areaService = areaService;
		this.licenceService = licenceService;
		this.languageService = languageService;
		this.areaGroupService = areaGroupService;
		this.emailTemplateService = emailTemplateService;
		this.userDetailsService = userDetailsService;

		this.initializeRoles();
		this.initializeLang();
		this.initializeLicence();
		this.initializeAreas();
		this.initializeTags();
		this.initializeUsers();
		this.initializeEmailTemplates();
	}

	private void initializeRoles() {
		Role admin = new Role(1L, "role.admin", "Admin", Collections.singleton(PermissionEnum.ADMIN_AUTHORITY));
		Role business = new Role(2L, "role.business", "Business", Collections.singleton(PermissionEnum.BUSINESS_AUTHORITY));
		Role user = new Role(3L, "role.user", "User", Collections.singleton(PermissionEnum.USER_AUTHORITY));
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

	private void initializeAreas() {
		AreaGroup cyclades = new AreaGroup(1L, "area.group.cyclades");
		AreaGroup ionian = new AreaGroup(2L, "area.group.ionian");
		AreaGroup sporades = new AreaGroup(3L, "area.group.sporades");
		AreaGroup dodecanese = new AreaGroup(4L, "area.group.dodecanese");
		AreaGroup saronic = new AreaGroup(5L, "area.group.saronic");
		AreaGroup peloponnese = new AreaGroup(6L, "area.group.peloponnese");
		AreaGroup crete = new AreaGroup(7L, "area.group.crete");
		AreaGroup northernGreece = new AreaGroup(8L, "area.group.northern.greece");
		areaGroupService.save(Arrays.asList(
				cyclades,
				ionian,
				sporades,
				dodecanese,
				saronic,
				peloponnese,
				crete,
				northernGreece
		));

		Area mykonos = new Area(1L, "area.mykonos", cyclades);
		areaService.save(Collections.singletonList(mykonos));
	}

	private void initializeTags() {
		Tag party = new Tag(1L, "Party");
		Tag relax = new Tag(2L, "Relax");
		Tag adventure = new Tag(3L, "Adventure");
		Tag nightSailing = new Tag(4L, "Night Sailing");
		tagService.save(Arrays.asList(party, relax, adventure, nightSailing));
	}

	private void initializeEmailTemplates() {

		EmailTranslation registerEn = new EmailTranslation(
				1L,
				Locale.ENGLISH,
				"Verify email",
				"<p>To verify your e-mail address, please click the link below:</p>\n" +
						"<a th:href=\"${confirmationLink}\">Verify</a>"
		);
		EmailTranslation passwordForgotEn = new EmailTranslation(
				2L,
				Locale.ENGLISH,
				"Forgot Password",
				"<span th:text=\"|Dear ${firstName},|\"></span>\n" +
						"<p>follow the link below to change your password:</p>\n" +
						"<a th:href=\"${changePasswordLink}\">Change password</a>\n" +
						"<p>If it wasn't you, please ignore this email.</p>"
		);
		EmailTranslation passwordChangedEn = new EmailTranslation(
				3L,
				Locale.ENGLISH,
				"Password changed",
				"<span th:text=\"'Dear ' + ${firstName} + ','\"></span>\n" +
						"<p>Your password was successfully changed.</p>"
		);

		EmailTemplate register = new EmailTemplate(1L, EmailEvent.REGISTER, Set.of(registerEn));
		EmailTemplate passwordForgot = new EmailTemplate(2L, EmailEvent.PASSWORD_FORGOT, Set.of(passwordForgotEn));
		EmailTemplate passwordChanged = new EmailTemplate(3L, EmailEvent.PASSWORD_CHANGE, Set.of(passwordChangedEn));

		emailTemplateService.save(Arrays.asList(
				register,
				passwordForgot,
				passwordChanged
		));
	}

	private void initializeUsers() {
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

		User thanosAdmin = new User(1L, new HashSet<>(Arrays.asList(user, admin)), "thanos.tourik@gmail.com", password, thanosAdminDetails);
		User thanosBusiness = new User(2L, new HashSet<>(Arrays.asList(user, business)), "thanos.tourik+business@gmail.com", password, thanosBusinessDetails);
		User thanosUser = new User(3L, Collections.singleton(user), "thanos.tourik+user@gmail.com", password, thanosUserDetails);

		User billAdmin = new User(4L, new HashSet<>(Arrays.asList(user, admin)), "vaskort@gmail.com", password, billAdminDetails);
		User billBusiness = new User(5L, new HashSet<>(Arrays.asList(user, business)), "vaskort+business@gmail.com", password, billBusinessDetails);
		User billUser = new User(6L, Collections.singleton(user), "vaskort+user@gmail.com", password, billUserDetails);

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
	}
}
