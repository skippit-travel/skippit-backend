package com.skippit.rest.settings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.file.ImageDto;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.user.UserService;
import com.skippit.transform.TransformFile;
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
    private final MediaUrls mediaUrls;


	private final UserService userService;

	/**
	 * Constructor
	 *
	 * @param userService UserService
	 */
	@Autowired
	public UserPhotoRest(UserService userService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
		this.userService = userService;
	}

	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser authUser) {
		User user = userService.findOne(authUser.getId());

		ImageDto dto = user.getUserDetails().getPhotos()
				.stream()
				.findFirst()
				.map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
				.orElse(new ImageDto());

		return ResponseEntity.ok(dto);
	}
}
