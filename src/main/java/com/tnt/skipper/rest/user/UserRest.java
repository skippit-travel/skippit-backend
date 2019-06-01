package com.tnt.skipper.rest.user;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    private UserService userService;
    private BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param userService
	 * @param businessAccountService
	 */
	@Autowired
	public UserRest(
    		UserService userService,
			BusinessAccountService businessAccountService) {
    	this.userService = userService;
    	this.businessAccountService = businessAccountService;
	}

	/**
	 *
	 * @return
	 */
    @GetMapping
    public ResponseEntity<?> get() {
        Iterable<User> users = userService.findAll();
		List<UserDto> userDtos = StreamSupport.stream(users.spliterator(), false)
				.map(TransformUser::toDto)
				.collect(Collectors.toList());
        return new ResponseEntity<>(userDtos, HttpStatus.OK);
    }

	/**
	 *
	 * @param user
	 * @return
	 */
	@DeleteMapping
    public ResponseEntity<?> delete(@AuthenticationPrincipal User user) {

		// Delete account with associations and user
		businessAccountService.deleteAccount(user);
    	userService.delete(user.getId());

    	// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}
}