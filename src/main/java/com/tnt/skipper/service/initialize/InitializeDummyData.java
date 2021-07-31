package com.tnt.skipper.service.initialize;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.account.Phone;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.general.Tag;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.model.qualification.Qualification;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.availability.AvailabilityConfigService;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformAvailabilityItem;
import com.tnt.skipper.transform.TransformLicence;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.transform.TransformUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

@Service
@DependsOn({ "initializeDatabase" })
@Transactional(propagation= Propagation.REQUIRED)
@ConditionalOnProperty(prefix = "skippit", name = "initialize.dummy", havingValue = "true")
public class InitializeDummyData {

	private final RoleService roleService;
	private final UserService userService;
	private final AccountService accountService;
	private final UserDetailsService userDetailsService;
	private final AvailabilityConfigService availabilityConfigService;

	/**
	 *
	 * @param roleService RoleService
	 * @param userService UserService
	 * @param accountService AccountService
	 * @param userDetailsService UserDetailsService
	 * @param availabilityConfigService AvailabilityConfigService
	 */
	@Autowired
	public InitializeDummyData(
			RoleService roleService,
			UserService userService,
			AccountService accountService,
			UserDetailsService userDetailsService,
			AvailabilityConfigService availabilityConfigService
	) {
		this.roleService = roleService;
		this.userService = userService;
		this.accountService = accountService;
		this.userDetailsService = userDetailsService;
		this.availabilityConfigService = availabilityConfigService;

		this.initializeDummySkippers();
	}

	private void initializeDummySkippers() {
		var password = "{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2";
		var businessRole = roleService.findOne(2L);
		var userRole = roleService.findOne(3L);

		// Setup Qualification
		var qualification = new Qualification();
		qualification.setLicence(TransformLicence.get(1L, null, null));

		// Setup languages
		var english = new Language(1L ,null, null, null);
		var greek = new Language(2L, null, null, null);

		// Setup area groups
		var cyclades = new AreaGroup(1L, "area.group.cyclades");
		var ionian = new AreaGroup(2L, "area.group.ionian");
		var sporades = new AreaGroup(3L, "area.group.sporades");
		var dodecanese = new AreaGroup(4L, "area.group.dodecanese");

		// Setup tags
		var party = new Tag(1L, "Party");
		var relax = new Tag(2L, "Relax");
		var adventure = new Tag(3L, "Adventure");

		// Create 20 UserDetails
		List<UserDetails> userDetails = LongStream.range(0, 20)
				.mapToObj(i -> TransformUserDetails.get("Thanos_" + i, "Tourikas"))
				.collect(Collectors.toList());

		// Save userDetails and create a User for each
		List<User> users = StreamSupport.stream(userDetailsService.save(userDetails).spliterator(), false)
				.map(userDetail -> {
					var email = "thanos.tourik+business_" + userDetail.getId() + "@gmail.com";
					return TransformUser.get(new HashSet<>(Arrays.asList(userRole, businessRole)), email, password, userDetail);
				})
				.collect(Collectors.toList());

		// Save users and create a skipper account for each
		List<Account> accounts = StreamSupport.stream(userService.save(users).spliterator(), false)
				.map(user -> {
					var account = new Account();
					account.setStatus(Status.ACTIVE);
					account.setUsers(Collections.singleton(user));
					account.setBirthday(LocalDate.now());
					account.setPhone(Phone.builder().dialCode("30").rawValue("1234567890").value("301234567890").build());
					account.setBio("Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.");
					account.setTypes(Collections.singleton(AccountType.SKIPPER));
					account.setLicenceTypes(new HashSet<>(Arrays.asList(LicenceType.POWERBOAT, LicenceType.SAILBOAT)));
					account.setQualifications(Collections.singleton(qualification));
					account.setLanguages(new HashSet<>(Arrays.asList(english, greek)));
					account.setAreaGroups(new HashSet<>(Arrays.asList(cyclades, ionian, sporades, dodecanese)));
					account.setTags(new HashSet<>(Arrays.asList(party, relax, adventure)));
					return account;
				})
				.collect(Collectors.toList());

		// Save accounts and setup availabilities for each one
		List<AvailabilityConfig> availabilityConfigs = StreamSupport.stream(accountService.save(accounts).spliterator(), false)
				.map(account -> {
					var availabilityConfig = new AvailabilityConfig();
					availabilityConfig.setAccount(account);
					availabilityConfig.setMinDays(2);
					availabilityConfig.setMaxDays(7);
					availabilityConfig.setRequireApproval(true);
					availabilityConfig.setAvailabilities(getAvailabilities(availabilityConfig));
					return availabilityConfig;
				})
				.collect(Collectors.toList());
		availabilityConfigService.save(availabilityConfigs);
	}

	private List<Availability> getAvailabilities(AvailabilityConfig config) {
		var availability = new Availability();
		availability.setEurocents(57800L);
		availability.setAvailabilityConfig(config);
		availability.setItems(
			LocalDate.now()
				.datesUntil(LocalDate.now().plusDays(30))
				.map(day -> TransformAvailabilityItem.get(day, availability))
				.collect(Collectors.toList())
		);
		return Collections.singletonList(availability);
	}
}
