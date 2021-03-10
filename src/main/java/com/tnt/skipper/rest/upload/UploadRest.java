package com.tnt.skipper.rest.upload;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.file.OwnerType;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.service.file.UploadFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/media")
public class UploadRest {

	private final UploadFacade uploadFacade;

	/**
	 *
	 * @param uploadFacade UploadFacade
	 */
	@Autowired
	public UploadRest(UploadFacade uploadFacade) {
		this.uploadFacade = uploadFacade;
	}

	@GetMapping("/images/{path1}/{path2}/{path3}/{filename}.**")
	public ResponseEntity get(@PathVariable Map<String, String> paths) {
		String filename = paths.remove("filename");
		String path = paths.values().stream().collect(Collectors.joining("/"));
		return ResponseEntity.ok("");
	}

	/**
	 * Upload Photos
	 *
	 * @param user Logged in user
	 * @param files Images to be uploaded
	 * @param uploadType What the upload refers to
	 * @return The response
	 * @throws IOException Writing and reading from file might result in exception
	 */
	@PostMapping(value = "/upload")
	public ResponseEntity<Object> upload(
			@CurrentUser AuthUser user,
			@RequestParam UploadType uploadType,
			@RequestParam(required = false) String owner,
			@RequestParam OwnerType ownerType,
			@RequestParam MultipartFile[] files
	) throws IOException {

		if ( files.length == 0 ) {
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body("No images selected");
		}

		List<FileDto> dtos = uploadFacade.upload(user, uploadType, owner, ownerType, files);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(dtos);
	}

	/**
	 * Delete files
	 *
	 * @param user Logged in user
	 * @param id Photo id to be deleted
	 * @return The response
	 */
	@DeleteMapping(value = "/{id}")
	public ResponseEntity<Object> deletePhoto(@CurrentUser AuthUser user, @PathVariable Long id) {
		uploadFacade.delete(user, id);
		return ResponseEntity.ok("");
	}
}
