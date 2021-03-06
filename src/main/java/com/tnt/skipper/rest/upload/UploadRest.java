package com.tnt.skipper.rest.upload;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.file.PhotoType;
import com.tnt.skipper.model.file.SkipperFile;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.file.ImageService;
import com.tnt.skipper.service.file.SkipperFileService;
import com.tnt.skipper.transform.TransformFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/upload")
public class UploadRest {

	private final ImageService imageService;
	private final AccountService accountService;
	private final SkipperFileService skipperFileService;

	/**
	 *
	 * @param imageService ImageService
	 * @param accountService AccountService
	 * @param skipperFileService SkipperFileService
	 */
	@Autowired
	public UploadRest(
			ImageService imageService,
			AccountService accountService,
			SkipperFileService skipperFileService
	) {
		this.imageService = imageService;
		this.accountService = accountService;
		this.skipperFileService = skipperFileService;
	}

	/**
	 * Upload Photos
	 *
	 * @param user Logged in user
	 * @param files Images to be uploaded
	 * @param type The type of the images being uploaded
	 * @return The response
	 * @throws IOException Writing and reading from file might result in exception
	 */
	@PostMapping(value = "/photos")
	public ResponseEntity<Object> upload(
			@CurrentUser AuthUser user,
			@RequestParam MultipartFile[] files,
			@RequestParam PhotoType type
	) throws IOException {

		if ( files.length == 0 ) {
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body("No images selected");
		}

		// Get account for user
		Account account = accountService.findByUser(user.getId());

		// Array list to hold created photos ids
		List<FileDto> photoDtos = new ArrayList<>();
		for ( MultipartFile file : files ) {

			// Save photos
			if (file.isEmpty()) continue;

			// Create database entry
			SkipperFile photo = new SkipperFile();
			photo.setFilename(UUID.randomUUID().toString());
			photo.setOriginalFilename(file.getOriginalFilename());
			photo.setContentType(file.getContentType());
			photo.setOriginalSize(file.getSize());
			photo.setAccount(account);
			photo.setType(type);
			photo = skipperFileService.save(photo);

			// Create files in file system
			Map<SkipperFile.SIZE, BufferedImage> imageMap = imageService.generateSizes(file);
			imageService.writeToFileSystem(photo.getFilename(), imageMap);

			// Add photo id to the response object
			photoDtos.add(TransformFile.toDto((photo)));
		}

		// Validate and update status
		accountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.status(HttpStatus.CREATED).body(photoDtos);
	}

	/**
	 * Step 2 - Photos
	 * Delete photos
	 *
	 * @param user Logged in user
	 * @param id Photo id to be deleted
	 * @return The response
	 */
	@DeleteMapping(value = "/photos/{id}")
	public ResponseEntity<Object> deletePhoto(@CurrentUser AuthUser user, @PathVariable Long id) {
		// TODO: check if logged in user is the owner of the photo before deleting

		// Delete the photo
		skipperFileService.delete(id);

		// Get account for user
		Account account = accountService.findByUser(user.getId());

		// Validate and update status
		accountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
