package com.tnt.skipper.rest.business.account;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.file.PhotoType;
import com.tnt.skipper.model.file.SkipperFile;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.file.SkipperFileService;
import com.tnt.skipper.transform.TransformFile;
import com.tnt.skipper.validation.account.business.BusinessAccountBasicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountCharacterValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountCharacteristicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountLicenceValidation;
import org.imgscalr.Scalr;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/business-account")
public class BusinessAccountRest {

	private Logger logger = LoggerFactory.getLogger(BusinessAccountRest.class);

	@Value("${skipper.upload.path.images}")
	private String PHOTOS_PATH;
	private SkipperFileService skipperFileService;
	private BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param skipperFileService
	 * @param businessAccountService
	 */
	@Autowired
	public BusinessAccountRest(SkipperFileService skipperFileService, BusinessAccountService businessAccountService) {
		this.skipperFileService = skipperFileService;
		this.businessAccountService = businessAccountService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@AuthenticationPrincipal User user) {
		return ResponseEntity.ok(businessAccountService.getDtoByUser(user.getId()));
	}

	/**
	 * Step 1 - Basics
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/basics")
	public ResponseEntity<?> basics(@AuthenticationPrincipal User user, @Validated({ BusinessAccountBasicsValidation.class }) @RequestBody BusinessAccountDto dto) {

		// Update account basics
		BusinessAccount account = businessAccountService.updateBasics(user, dto);

		// Validate and update status
		businessAccountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 2 - Photos
	 * @param user
	 * @param files
	 * @param type
	 * @return
	 * @throws IOException
	 */
	@PostMapping(value = "/photos")
	public ResponseEntity<?> upload(
			@AuthenticationPrincipal User user,
			@RequestParam MultipartFile[] files,
			@RequestParam PhotoType type) throws IOException {

		// Get account for user
		BusinessAccount account = businessAccountService.findByUser(user.getId());

		// Get file name
		String fileName = Arrays
				.stream(files)
				.map(MultipartFile::getOriginalFilename)
				.filter(x -> !StringUtils.isEmpty(x))
				.collect(Collectors.joining(" , "));

		// If fileName is empty send error response
		if ( StringUtils.isEmpty(fileName) ) {
			return new ResponseEntity<>("Please select a photo", HttpStatus.NO_CONTENT);
		}

		File directory = new File(PHOTOS_PATH); // Create directory if it does not exist
		if ( !directory.exists() ) {
			directory.mkdirs();
		}

		List<FileDto> photoDtos = new ArrayList<>(); // Array list to hold created photos ids
		for ( MultipartFile file:files ) {

			// Save photos
			if (file.isEmpty()) continue;

			SkipperFile photo = new SkipperFile();
			photo.setFilename(UUID.randomUUID().toString());
			photo.setOriginalFilename(file.getOriginalFilename());
			photo.setContentType(file.getContentType());
			photo.setOriginalSize(file.getSize());
			photo.setAccount(account);
			photo.setType(type);
			photo = skipperFileService.save(photo);

			// Generate 3 sizes of the same image
			BufferedImage image = null;
			try {
				image = ImageIO.read(file.getInputStream());
			} catch (IOException e) {
				e.printStackTrace();
			}
			BufferedImage thumbnail = Scalr.resize(image, Scalr.Method.ULTRA_QUALITY, Scalr.Mode.FIT_TO_WIDTH, SkipperFile.SIZE_THUMBNAIL, SkipperFile.SIZE_THUMBNAIL, Scalr.OP_ANTIALIAS);
			BufferedImage small = Scalr.resize(image, Scalr.Method.ULTRA_QUALITY, Scalr.Mode.FIT_TO_WIDTH, SkipperFile.SIZE_SMALL, SkipperFile.SIZE_SMALL, Scalr.OP_ANTIALIAS);
			BufferedImage medium = Scalr.resize(image, Scalr.Method.ULTRA_QUALITY, Scalr.Mode.FIT_TO_WIDTH, SkipperFile.SIZE_MEDIUM, SkipperFile.SIZE_MEDIUM, Scalr.OP_ANTIALIAS);
			BufferedImage large = Scalr.resize(image, Scalr.Method.ULTRA_QUALITY, Scalr.Mode.FIT_TO_WIDTH, SkipperFile.SIZE_LARGE, SkipperFile.SIZE_LARGE, Scalr.OP_ANTIALIAS);

			// Save the actual Images
			String path = SkipperFileService.createDirectory(PHOTOS_PATH, photo.getFilename());
			String imagePath = path + "/" + photo.getFilename() + "-";
			Files.write(Paths.get(imagePath + SkipperFile.SIZE_THUMBNAIL + ".jpg"), SkipperFileService.convertToBytes(SkipperFileService.dropAlpha(thumbnail)));
			Files.write(Paths.get(imagePath + SkipperFile.SIZE_SMALL + ".jpg"), SkipperFileService.convertToBytes(SkipperFileService.dropAlpha(small)));
			Files.write(Paths.get(imagePath + SkipperFile.SIZE_MEDIUM + ".jpg"), SkipperFileService.convertToBytes(SkipperFileService.dropAlpha(medium)));
			Files.write(Paths.get(imagePath + SkipperFile.SIZE_LARGE + ".jpg"), SkipperFileService.convertToBytes(SkipperFileService.dropAlpha(large)));

			// Add photo id to the response object
			photoDtos.add(TransformFile.toDto((photo)));
		}

		// Validate and update status
		businessAccountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.status(HttpStatus.CREATED).body(photoDtos);
	}

	/**
	 * Step 2 - Photos
	 * Delete photos
	 *
	 * @param user
	 * @param id
	 * @return
	 */
	@DeleteMapping(value = "/photos/{id}")
	public ResponseEntity<?> deletePhoto(@AuthenticationPrincipal User user, @PathVariable Long id) {
		// TODO: check if logged in user is the owner of the photo before deleting

		// Delete the photo
		skipperFileService.delete(id);

		// Get account for user
		BusinessAccount account = businessAccountService.findByUser(user.getId());

		// Validate and update status
		businessAccountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 3 - Characteristics
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/characteristics")
	public ResponseEntity<?> characteristics(@AuthenticationPrincipal User user, @Validated({ BusinessAccountCharacteristicsValidation.class }) @RequestBody BusinessAccountDto dto) {

		// Get account for user
		BusinessAccount account = businessAccountService.findByUser(user.getId());

		// Update account characteristics
		businessAccountService.updateCharacteristics(account, dto);

		// Validate and update status
		businessAccountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 4 - Licence
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/licence")
	public ResponseEntity<?> licence(@AuthenticationPrincipal User user, @Validated({ BusinessAccountLicenceValidation.class }) @RequestBody BusinessAccountDto dto) {

		// Get account for user
		BusinessAccount account = businessAccountService.findByUser(user.getId());

		// Update account licence
		businessAccountService.updateLicence(account, dto);

		// Validate and update status
		businessAccountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 5 - Character
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/character")
	public ResponseEntity<?> character(@AuthenticationPrincipal User user, @Validated({ BusinessAccountCharacterValidation.class }) @RequestBody BusinessAccountDto dto) {

		// Get account for user
		BusinessAccount account = businessAccountService.findByUser(user.getId());

		// Update account character
		businessAccountService.updateCharacter(account, dto);

		// Validate and update status
		businessAccountService.validateAndUpdateStatus(account);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@DeleteMapping
	public ResponseEntity<?> delete(@AuthenticationPrincipal User user) {

		// Delete account, associations and user
		businessAccountService.deleteAccount(user);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}

	/**
	 *
	 * @param user
	 * @param id
	 * @return
	 */
	@DeleteMapping(value = "/{id}")
	public ResponseEntity<?> delete(@AuthenticationPrincipal User user, @PathVariable Long id) {

		// Delete account and associations
		businessAccountService.deleteAccount(id);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}
}
