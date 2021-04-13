package com.tnt.skipper.rest.settings;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/settings/image")
public class UserPhotoRest {

	private final UserService userService;

	/**
	 * Constructor
	 *
	 * @param userService UserService
	 */
	@Autowired
	public UserPhotoRest(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser authUser) {
		User user = userService.findOne(authUser.getId());

		FileDto dto = user.getUserDetails().getPhotos()
				.stream()
				.findFirst()
				.map(TransformFile::toDto)
				.orElse(new FileDto());

		return ResponseEntity.ok(dto);
	}
}
