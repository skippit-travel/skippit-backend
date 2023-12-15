package com.tnt.skipper.service.initialize;

import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.model.qualification.Qualification;
import com.tnt.skipper.model.qualification.QualificationType;
import com.tnt.skipper.model.role.PermissionEnum;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.area.AreaGroupService;
import com.tnt.skipper.service.area.AreaService;
import com.tnt.skipper.service.email.EmailTemplateService;
import com.tnt.skipper.service.general.TagService;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.qualification.QualificationService;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.*;
import com.tnt.skipper.transform.area.TransformArea;
import com.tnt.skipper.transform.area.TransformAreaGroup;
import com.tnt.skipper.transform.email.TransformEmailTemplate;
import com.tnt.skipper.transform.email.TransformEmailTranslation;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.transform.product.crew.TransformQualification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(propagation= Propagation.REQUIRED)
@ConditionalOnProperty(prefix = "skippit", name = "initialize.database", havingValue = "true")
public class InitializeDatabase {

	private final TagService tagService;
	private final RoleService roleService;
	private final UserService userService;
	private final AreaService areaService;
	private final LanguageService languageService;
	private final AreaGroupService areaGroupService;
	private final QualificationService qualificationService;
	private final EmailTemplateService emailTemplateService;
	private final UserDetailsService userDetailsService;

	/**
	 *
	 * @param tagService TagService
	 * @param roleService RoleService
	 * @param userService UserService
	 * @param areaService AreaService
	 * @param languageService LanguageService
	 * @param areaGroupService AreaGroupService
	 * @param qualificationService QualificationService
	 * @param emailTemplateService EmailTemplateService
	 * @param userDetailsService UserDetailsService
	 */
	@Autowired
	public InitializeDatabase(
			TagService tagService,
			RoleService roleService,
			UserService userService,
			AreaService areaService,
			LanguageService languageService,
			AreaGroupService areaGroupService,
			QualificationService qualificationService,
			EmailTemplateService emailTemplateService,
			UserDetailsService userDetailsService
	) {
		this.tagService = tagService;
		this.roleService = roleService;
		this.userService = userService;
		this.areaService = areaService;
		this.languageService = languageService;
		this.areaGroupService = areaGroupService;
		this.qualificationService = qualificationService;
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
		var admin = TransformRole.get(1L, "role.admin", "Admin", Collections.singleton(PermissionEnum.ADMIN_AUTHORITY));
		var business = TransformRole.get(2L, "role.business", "Business", Collections.singleton(PermissionEnum.BUSINESS_AUTHORITY));
		var user = TransformRole.get(3L, "role.user", "User", Collections.singleton(PermissionEnum.USER_AUTHORITY));
		roleService.save(Arrays.asList(admin, business, user));
	}

	private void initializeLang() {
		var english = TransformLanguage.get(1L, "lang.english", "English", "EN");
		var greek = TransformLanguage.get(2L, "lang.greek", "Greek", "GR");
		languageService.save(Arrays.asList(english, greek));
	}

	private void initializeLicence() {
		List<Qualification> licences = Arrays.asList(
			//
			// SAILBOAT
			//
			// UK
			TransformQualification.get(2L, "RYA/MCA Yachtmaster™ Ocean certificate of competence", "UK", QualificationType.LICENCE),
			TransformQualification.get(3L, "RYA/MCA Yachtmaster™ Offshore certificate of competence", "UK", QualificationType.LICENCE),
			TransformQualification.get(4L, "RYA/MCA Yachtmaster™ Coastal", "UK", QualificationType.LICENCE),
			TransformQualification.get(5L, "RYA/MCA Day Skipper Practical certificate", "UK", QualificationType.LICENCE),
			// GR
			TransformQualification.get(6L, "GR Offshore Sailing Certification/Certificate", "GR", QualificationType.LICENCE),

			//
			// POWERBOAT
			//
			// UK
			TransformQualification.get(7L, "RYA/MCA Advanced Powerboat certificate of competence", "UK", QualificationType.LICENCE),
			TransformQualification.get(8L, "RYA/MCA Powerboat Level 2 certificate", "UK", QualificationType.LICENCE),
			TransformQualification.get(9L, "RYA/MCA Commercial Endorsement", "UK", QualificationType.LICENCE),
			// GR
			TransformQualification.get(10L, "GR motorboat Certificate/Certification", "GR", QualificationType.LICENCE),

			//
			// SAILBOAT, POWERBOAT
			//
			// INTERNATIONAL
			TransformQualification.get(11L, "International Certificate of Competence (ΙCC)", "INT", QualificationType.LICENCE),
			// GR
			TransformQualification.get(12L, "Captain Class C΄", "GR", QualificationType.LICENCE),
			TransformQualification.get(13L, "Captain Class Β΄ Certified by Hellenic Republic", "GR", QualificationType.LICENCE),
			TransformQualification.get(14L, "Captain Class Α΄ Hellenic Republic Ministry Of  Maritime and Insular Policy Seafarers Training Directorate", "GR", QualificationType.LICENCE),

			//
			// OTHER QUALIFICATIONS
			//
			TransformQualification.get(15L, "RYA/MCA Commercial Endorsement", "UK", QualificationType.GENERIC),
			TransformQualification.get(16L, "RYA/MCA Day Skipper shorebased certificate", "UK", QualificationType.GENERIC),
			TransformQualification.get(17L, "RYA/MCA Yachtmaster™ Ocean shorebased certificate", "UK", QualificationType.GENERIC),
			TransformQualification.get(18L, "RYA/MCA Marine Radio Short Range certificate", "UK", QualificationType.GENERIC),
			TransformQualification.get(19L, "RYA/MCATransformQualification.get Basic Sea Survival certificate", "UK", QualificationType.GENERIC),
			TransformQualification.get(20L, "RYA/MCA First Aid certificate", "UK", QualificationType.GENERIC),
			TransformQualification.get(21L, "RYA/MCA Diesel Engine certificate", "UK", QualificationType.GENERIC),
			TransformQualification.get(22L, "STCW  Basic Safety Training ", "INT", QualificationType.GENERIC)
		);
		qualificationService.save(licences);
	}

	private void initializeAreas() {
		var cyclades = TransformAreaGroup.get(1L, "area.group.cyclades");
		var ionian = TransformAreaGroup.get(2L, "area.group.ionian");
		var sporades = TransformAreaGroup.get(3L, "area.group.sporades");
		var dodecanese = TransformAreaGroup.get(4L, "area.group.dodecanese");
		var saronic = TransformAreaGroup.get(5L, "area.group.saronic");
		var peloponnese = TransformAreaGroup.get(6L, "area.group.peloponnese");
		var crete = TransformAreaGroup.get(7L, "area.group.crete");
		var northernGreece = TransformAreaGroup.get(8L, "area.group.northern.greece");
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

		var mykonos = TransformArea.get(1L, "area.mykonos", cyclades);
		areaService.save(Collections.singletonList(mykonos));
	}

	private void initializeTags() {
		var party = TransformTag.get(1L, "Party");
		var relax = TransformTag.get(2L, "Relax");
		var adventure = TransformTag.get(3L, "Adventure");
		var nightSailing = TransformTag.get(4L, "Night Sailing");
		tagService.save(Arrays.asList(party, relax, adventure, nightSailing));
	}

	private void initializeEmailTemplates() {

		var registerEn = TransformEmailTranslation.get(
				1L,
				Locale.ENGLISH,
				"Verify email",
				"<p>To verify your e-mail address, please click the link below:</p>\n" +
						"<a th:href=\"${confirmationLink}\">Verify</a>"
		);
		var passwordForgotEn = TransformEmailTranslation.get(
				2L,
				Locale.ENGLISH,
				"Forgot Password",
				"<span th:text=\"|Dear ${firstName},|\"></span>\n" +
						"<p>follow the link below to change your password:</p>\n" +
						"<a th:href=\"${changePasswordLink}\">Change password</a>\n" +
						"<p>If it wasn't you, please ignore this email.</p>"
		);
		var passwordChangedEn = TransformEmailTranslation.get(
				3L,
				Locale.ENGLISH,
				"Password changed",
				"<span th:text=\"'Dear ' + ${firstName} + ','\"></span>\n" +
						"<p>Your password was successfully changed.</p>"
		);

		var register = TransformEmailTemplate.get(1L, EmailEvent.REGISTER, Set.of(registerEn));
		var passwordForgot = TransformEmailTemplate.get(2L, EmailEvent.PASSWORD_FORGOT, Set.of(passwordForgotEn));
		var passwordChanged = TransformEmailTemplate.get(3L, EmailEvent.PASSWORD_CHANGE, Set.of(passwordChangedEn));

		emailTemplateService.save(Arrays.asList(
				register,
				passwordForgot,
				passwordChanged
		));
	}

	private void initializeUsers() {
		var password = "{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2";

		var admin = roleService.findOne(1L);
		var business = roleService.findOne(2L);
		var user = roleService.findOne(3L);

		UserDetails thanosAdminDetails = TransformUserDetails.get(1L, "Thanos", "Tourikas");
		UserDetails thanosBusinessDetails = TransformUserDetails.get(2L, "Thanos", "Tourikas");
		UserDetails thanosUserDetails = TransformUserDetails.get(3L, "Thanos", "Tourikas");

		UserDetails billAdminDetails = TransformUserDetails.get(4L, "Vasilis", "Kortsimelidis");
		UserDetails billBusinessDetails = TransformUserDetails.get(5L, "Vasilis", "Kortsimelidis");
		UserDetails billUserDetails = TransformUserDetails.get(6L, "Vasilis", "Kortsimelidis");

		User thanosAdmin = TransformUser.get(1L, new HashSet<>(Arrays.asList(user, admin)), "thanos.tourik@gmail.com", password, thanosAdminDetails);
		User thanosBusiness = TransformUser.get(2L, new HashSet<>(Arrays.asList(user, business)), "thanos.tourik+business@gmail.com", password, thanosBusinessDetails);
		User thanosUser = TransformUser.get(3L, Collections.singleton(user), "thanos.tourik+user@gmail.com", password, thanosUserDetails);

		User billAdmin = TransformUser.get(4L, new HashSet<>(Arrays.asList(user, admin)), "vaskort@gmail.com", password, billAdminDetails);
		User billBusiness = TransformUser.get(5L, new HashSet<>(Arrays.asList(user, business)), "vaskort+business@gmail.com", password, billBusinessDetails);
		User billUser = TransformUser.get(6L, Collections.singleton(user), "vaskort+user@gmail.com", password, billUserDetails);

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
