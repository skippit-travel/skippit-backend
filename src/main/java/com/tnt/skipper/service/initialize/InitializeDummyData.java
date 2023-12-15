package com.tnt.skipper.service.initialize;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.CrewType;
import com.tnt.skipper.model.product.crew.Phone;
import com.tnt.skipper.model.product.crew.assoc.CrewQualificationAssoc;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.*;
import com.tnt.skipper.transform.area.TransformAreaGroup;
import com.tnt.skipper.transform.general.TransformTag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

@Service
@DependsOn({ "initializeDatabase" })
@Transactional(propagation= Propagation.REQUIRED)
@ConditionalOnProperty(prefix = "skippit", name = "initialize.dummy", havingValue = "true")
public class InitializeDummyData {

	private final RoleService roleService;
	private final UserService userService;
	private final CrewService crewService;
	private final UserDetailsService userDetailsService;
	private final AvailabilityService availabilityService;

	/**
	 *
	 * @param roleService RoleService
	 * @param userService UserService
	 * @param crewService CrewService
	 * @param userDetailsService UserDetailsService
	 * @param availabilityService AvailabilityService
	 */
	@Autowired
	public InitializeDummyData(
			RoleService roleService,
			UserService userService,
			CrewService crewService,
			UserDetailsService userDetailsService,
			AvailabilityService availabilityService
	) {
		this.roleService = roleService;
		this.userService = userService;
		this.crewService = crewService;
		this.userDetailsService = userDetailsService;
		this.availabilityService = availabilityService;

		this.initializeDummySkippers();
	}

	private void initializeDummySkippers() {
		var password = "{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2";
		var businessRole = roleService.findOne(2L);
		var userRole = roleService.findOne(3L);

		// Setup Qualification
		var qualification = new CrewQualificationAssoc();
		// TODO: fix this
//		qualification.setLicence(TransformLicence.get(1L, null, null));

		// Setup languages
		var english = TransformLanguage.get(1L ,null, null, null);
		var greek = TransformLanguage.get(2L, null, null, null);

		// Setup area groups
		var cyclades = TransformAreaGroup.get(1L, "area.group.cyclades");
		var ionian = TransformAreaGroup.get(2L, "area.group.ionian");
		var sporades = TransformAreaGroup.get(3L, "area.group.sporades");
		var dodecanese = TransformAreaGroup.get(4L, "area.group.dodecanese");

		// Setup tags
		var party = TransformTag.get(1L, "Party");
		var relax = TransformTag.get(2L, "Relax");
		var adventure = TransformTag.get(3L, "Adventure");

		// Create 20 UserDetails
		List<UserDetails> userDetails = LongStream.range(0, 20)
				.mapToObj(i -> TransformUserDetails.get("Thanos_" + i, "Tourikas"))
				.toList();

		// Save userDetails and create a User for each
		List<User> users = userDetailsService.save(userDetails).stream()
				.map(userDetail -> {
					var email = "thanos.tourik+business_" + userDetail.getId() + "@gmail.com";
					return TransformUser.get(new HashSet<>(Arrays.asList(userRole, businessRole)), email, password, userDetail);
				})
				.toList();

		// Save users and create a skipper crew for each
		List<Crew> crews = userService.save(users).stream()
				.map(user -> {
					var crew = new Crew();
					crew.setStatus(Status.ACTIVE);
					crew.setUsers(Collections.singleton(user));
					crew.setBirthday(LocalDate.now());
					crew.setPhone(Phone.builder().dialCode("30").rawValue("1234567890").value("301234567890").build());
					crew.setBio("Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.");
					crew.setTypes(Collections.singleton(CrewType.SKIPPER));
					crew.setLicenceTypes(new HashSet<>(Arrays.asList(LicenceType.POWERBOAT, LicenceType.SAILBOAT)));
					crew.setQualifications(Collections.singleton(qualification));
					crew.setLanguages(new HashSet<>(Arrays.asList(english, greek)));
					crew.setAreaGroups(new HashSet<>(Arrays.asList(cyclades, ionian, sporades, dodecanese)));
					crew.setTags(new HashSet<>(Arrays.asList(party, relax, adventure)));
					return crew;
				})
				.toList();

		// Save crews and setup availabilities for each one
		List<Availability> availabilities = crewService.save(crews).stream()
				.map(crew -> {
					var availability = new Availability();
					availability.setCrew(crew);
					availability.setMinDays(2);
					availability.setMaxDays(7);
					availability.setRequireApproval(true);
					availability.setAvailabilityPeriods(getAvailabilities(availability));
					return availability;
				})
				.toList();
		availabilityService.save(availabilities);
	}

	private Set<AvailabilityPeriod> getAvailabilities(Availability config) {
		var availability = new AvailabilityPeriod();
		availability.setAmount(57800L);
		availability.setAvailability(config);
        availability.setDates(
            LocalDate.now()
                .datesUntil(LocalDate.now().plusDays(30))
                .map(date -> TransformAvailabilityDate.fromDto(availability, date))
                .collect(Collectors.toSet())
        );
		return Collections.singleton(availability);
	}
}
