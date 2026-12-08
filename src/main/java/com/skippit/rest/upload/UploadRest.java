package com.skippit.rest.upload;

import com.skippit.service.file.storage.MediaUrls;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.file.UploadFacade;
import com.skippit.service.product.crew.CrewService;
import com.skippit.service.message.ErrorService;
import com.skippit.transform.TransformFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "/api/media")
public class UploadRest {
    private final MediaUrls mediaUrls;


	private final UploadFacade uploadFacade;
	private final ErrorService errorService;
	private final CrewService crewService;
	private final ObjectMapper objectMapper;

	/**
	 * Constructor
	 *
	 * @param uploadFacade UploadFacade
	 * @param errorService ErrorMessageService
	 */
	@Autowired
	public UploadRest(UploadFacade uploadFacade, ErrorService errorService, CrewService crewService, MediaUrls mediaUrls, ObjectMapper objectMapper) {
        this.mediaUrls = mediaUrls;
		this.crewService = crewService;
		this.uploadFacade = uploadFacade;
		this.errorService = errorService;
		this.objectMapper = objectMapper;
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

		MediaMetadata mediaMeta = meta == null ? null : objectMapper.readValue(meta, MediaMetadata.class);

		List<SkippitFile.ContentType> allowedContentTypes = Arrays.asList(SkippitFile.ContentType.values());
		SkippitFile.ContentType contentType = SkippitFile.ContentType.get(file.getContentType());

		// if content type not allowed, continue
		if (!allowedContentTypes.contains(contentType)) {
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body(errorService.getError("media.content.type.not.allowed"));
		}

        Long mediaOwner = owner != null ? owner : user.getId();
		if (!canUploadFor(user, uploadType, mediaOwner)) {
			return ResponseEntity.notFound().build();
		}
		SkippitFile skippitFile = uploadFacade.upload(mediaOwner, uploadType, file, mediaMeta);

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(TransformFile.toDto(skippitFile, mediaUrls));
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

	private boolean canUploadFor(AuthUser user, UploadType uploadType, Long owner) {
		if (user.isAdmin()) {
			return true;
		}
		return switch (uploadType) {
			case USER -> owner.equals(user.getId());
			case COMPANY_LOGO -> true;
			case CV, GALLERY, QUALIFICATION, IDENTITY_CARD -> crewService.isOwner(user, owner);
		};
	}
}
