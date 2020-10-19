package com.tnt.skipper.rest.user;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/users")
public class UserRest {

    private final UserService userService;
    private final BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param userService UserService
	 * @param businessAccountService BusinessAccountService
	 */
	@Autowired
	public UserRest(UserService userService, BusinessAccountService businessAccountService) {
    	this.userService = userService;
    	this.businessAccountService = businessAccountService;
	}

	/**
	 * Get all users
	 * @return The response
	 */
    @GetMapping
    public ResponseEntity<Object> get() {
        Iterable<User> users = userService.findAll();
		List<UserDto> userDtos = StreamSupport.stream(users.spliterator(), false)
				.map(TransformUser::toDto)
				.collect(Collectors.toList());
        return ResponseEntity.ok(userDtos);
    }

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@DeleteMapping
    public ResponseEntity<Object> delete(@CurrentUser AuthUser user) {

		// Delete account with associations and user
		businessAccountService.deleteAccount(user.getId());
    	userService.delete(user.getId());

    	// Send the response
		return ResponseEntity.ok("");
	}
}