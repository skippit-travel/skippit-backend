package com.tnt.skipper.rest.profiles;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.business.profile.UserInfoDto;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.transform.TransformAccount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/profiles")
public class ProfilesRest {

	private final AccountService accountService;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 */
	@Autowired
	public ProfilesRest(AccountService accountService) {
		this.accountService = accountService;
	}

	/**
	 * Fetch skipper profile by id
	 *
	 * @param id The id of the profile to fetch
	 * @return The found profile
	 */
	@GetMapping(value = "/{id}")
	public ResponseEntity<Object> get(@PathVariable Long id) {
		var account = accountService.getActiveById(id);
		if ( account == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(HttpStatus.NOT_FOUND);
		}
		return ResponseEntity.ok(TransformAccount.toSkipper(account));
	}

	/**
	 * Get user info for profile viewing
	 *
	 * @param user Logged in user
	 * @param id The viewing profile id
	 * @return User info for profile
	 */
	@GetMapping(value = "/{id}/user-info")
	public ResponseEntity<Object> getUserInfo(@CurrentUser AuthUser user, @PathVariable Long id) {
		var dto = new UserInfoDto();
		var loggedProfile = accountService.getByUser(user.getId());
		if ( loggedProfile != null && id.equals(loggedProfile.getId()) ) {
			dto.setIsViewerProfileOwner(true);
		}

		return ResponseEntity.ok(dto);
	}
}
