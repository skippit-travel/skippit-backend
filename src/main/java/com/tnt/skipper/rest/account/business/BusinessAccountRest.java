package com.tnt.skipper.rest.account.business;

import com.tnt.skipper.dto.account.business.EditBusinessAccountDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.file.SkipperFile;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.service.file.SkipperFileService;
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
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.validation.Valid;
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
	private LoginService loginService;
	private SkipperFileService skipperFileService;
	private BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param loginService
	 * @param skipperFileService
	 * @param businessAccountService
	 */
	@Autowired
	public BusinessAccountRest(LoginService loginService, SkipperFileService skipperFileService, BusinessAccountService businessAccountService) {
		this.loginService = loginService;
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
		return ResponseEntity.ok(businessAccountService.getEditDtoByUser(user.getId()));
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @Valid @RequestBody EditBusinessAccountDto dto) {
		logger.info("Creating account for user: " + user.getEmail());

		// Create new account with associations
		BusinessAccount account = businessAccountService.createAccount(user, dto);

		// Create new access token after completing profile
		OAuth2AccessToken jwtToken = loginService.nativeWebLogin(user);

		// Send the response
		return new ResponseEntity<>(jwtToken, HttpStatus.CREATED);
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping
	public ResponseEntity<?> put(@AuthenticationPrincipal User user, @Valid @RequestBody EditBusinessAccountDto dto) {

		// Update account values and associations
		businessAccountService.updateAccount(dto);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}

	/**
	 * Step 1 - Basics
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/basics")
	public ResponseEntity<?> basics(@AuthenticationPrincipal User user, @Validated({ BusinessAccountBasicsValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account basics
		businessAccountService.updateBasics(user, dto);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 2 - Photos
	 * @param user
	 * @param files
	 * @return
	 * @throws IOException
	 */
	@PostMapping(value = "/photos")
	public ResponseEntity<?> upload(@AuthenticationPrincipal User user, @RequestParam MultipartFile[] files) throws IOException {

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
			FileDto photoDto = new FileDto();
			photoDto.setId(photo.getId());
			photoDto.setFilename(photo.getFilename());
			photoDtos.add(photoDto);
		}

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
		// TODO: check if logged ing user is the owner of the photo before deleting

		// Delete the photo
		skipperFileService.delete(id);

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
	public ResponseEntity<?> characteristics(@AuthenticationPrincipal User user, @Validated({ BusinessAccountCharacteristicsValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account characteristics
		businessAccountService.updateCharacteristics(dto);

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
	public ResponseEntity<?> licence(@AuthenticationPrincipal User user, @Validated({ BusinessAccountLicenceValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account licence
		businessAccountService.updateLicence(dto);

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
	public ResponseEntity<?> character(@AuthenticationPrincipal User user, @Validated({ BusinessAccountCharacterValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account character
		businessAccountService.updateCharacter(dto);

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
