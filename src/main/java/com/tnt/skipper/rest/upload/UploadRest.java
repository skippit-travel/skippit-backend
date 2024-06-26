package com.tnt.skipper.rest.upload;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.service.file.UploadFacade;
import com.tnt.skipper.service.file.UploadFilesystemFactory;
import com.tnt.skipper.service.message.ErrorService;
import com.tnt.skipper.transform.TransformFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/media")
public class UploadRest {

	private final UploadFacade uploadFacade;
	private final ErrorService errorService;

	/**
	 * Constructor
	 *
	 * @param uploadFacade UploadFacade
	 * @param errorService ErrorMessageService
	 */
	@Autowired
	public UploadRest(UploadFacade uploadFacade, ErrorService errorService) {
		this.uploadFacade = uploadFacade;
		this.errorService = errorService;
	}

	@GetMapping(value = "/images/{path1}/{path2}/{path3}/{filename}-{width}.**", produces = MediaType.IMAGE_JPEG_VALUE)
	public ResponseEntity<Object> get(
			@PathVariable String filename,
			@PathVariable String width
//			@PathVariable Map<String, String> paths
	) throws IOException
	{
		SkippitFile.SIZE size = SkippitFile.SIZE.get(width);

		if (size == null) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body("");
		}

		ByteArrayOutputStream outputStream = UploadFilesystemFactory
				.get(SkippitFile.ContentType.JPEG)
				.createSize(size, filename);

		return ResponseEntity.ok(outputStream.toByteArray());
	}

	/**
	 * Upload Photos
	 *
	 * @param user Logged in user
	 * @param file Images to be uploaded
	 * @param uploadType What the upload refers to
	 * @return The response
	 * @throws IOException Writing and reading from file might result in exception
	 */
	@PostMapping
	public ResponseEntity<Object> upload(
			@CurrentUser AuthUser user,
			@RequestParam UploadType uploadType,
			@RequestParam MultipartFile file,
            @RequestParam(required = false) Long owner,
			@RequestParam(required = false) String meta
		) throws IOException
	{
		if ( file == null || file.isEmpty() ) {
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body("No images selected");
		}

		ObjectMapper mapper = new ObjectMapper();
		MediaMetadata mediaMeta = mapper.readValue(meta, MediaMetadata.class);

		List<SkippitFile.ContentType> allowedContentTypes = Arrays.asList(SkippitFile.ContentType.values());
		SkippitFile.ContentType contentType = SkippitFile.ContentType.get(file.getContentType());

		// if content type not allowed, continue
		if (!allowedContentTypes.contains(contentType)) {
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body(errorService.getError("media.content.type.not.allowed"));
		}

        Long mediaOwner = owner != null ? owner : user.getId();
		SkippitFile skippitFile = uploadFacade.upload(mediaOwner, uploadType, file, mediaMeta);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(TransformFile.toDto(skippitFile));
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
