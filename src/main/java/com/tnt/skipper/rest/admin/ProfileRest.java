package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.business.profile.ProfileDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.transform.TransformProfile;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/admin/profiles")
public class ProfileRest {
	private final Logger logger = LoggerFactory.getLogger(ProfileRest.class);

	private final AccountService accountService;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 */
	@Autowired
	public ProfileRest(AccountService accountService) {
		this.accountService = accountService;
	}

	/**
	 * Get all profiles
	 *
	 * @param user Logged in user
	 * @return List of profiles
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {
		logger.info("Admin: Fetching all profiles");

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("");
		}

		List<ProfileDto> profiles = accountService.findAll()
				.stream()
				.map(TransformProfile::toDtoMin)
				.collect(Collectors.toList());

		return ResponseEntity.ok(profiles);
	}

	/**
	 * Approve profile, that is change it's status to ACTIVE
	 *
	 * @param user Logged in user
	 * @param id Profile id to approve
	 * @return Updated profile
	 */
	@PutMapping
	public ResponseEntity<Object> status(@CurrentUser AuthUser user, @RequestParam Long id, @RequestParam Status status) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("");
		}

		var profile = accountService.findOne(id);
		profile.setStatus(status);
		profile = accountService.save(profile);
		return ResponseEntity.ok(TransformProfile.toDtoMin(profile));
	}
}
