package com.skippit.rest.listings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.product.crew.Crew;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.file.SkippitFileService;
import com.skippit.service.product.crew.CrewService;
import com.skippit.transform.TransformFile;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.utils.ListUtils;
import com.skippit.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/admin/listings/skippers")
public class AdminListingsSkippersRest {
    private final MediaUrls mediaUrls;

	private final Logger logger = LoggerFactory.getLogger(AdminListingsSkippersRest.class);

	private final CrewService crewService;
    private final SkippitFileService fileService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
     * @param fileService SkippitFileService
	 */
	@Autowired
	public AdminListingsSkippersRest(CrewService crewService, SkippitFileService fileService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
		this.crewService = crewService;
        this.fileService = fileService;
	}

	/**
	 * Get all profiles
	 *
	 * @param user Logged in user
	 * @return List of profiles
	 */
	@GetMapping
	public ResponseEntity<List<CrewListingDto>> get(@CurrentUser AuthUser user) {
		logger.info("Admin: Fetching all crew");

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
                    .build();
		}

		List<CrewListingDto> profiles = crewService.findAll()
				.stream()
				.map(TransformCrew::toListingDtoMin)
				.toList();

		return ResponseEntity.ok(profiles);
	}

    /**
     * Retrieves the crew listing for a specific skipper.
     *
     * @param user      The logged-in user.
     * @param skipperId The ID of the skipper.
     * @return CrewListingDto
     */
    @GetMapping("/{skipperId}")
    public ResponseEntity<CrewListingDto> get(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        if (!user.isAdmin()) {
            return ResponseEntity.notFound().build();
        }

        Crew crew = crewService.findOne(skipperId);
        List<SkippitFile> idPhotos = fileService.findIdPhotos(skipperId);

        CrewListingDto dto = TransformCrew.toAdminListingDto(crew, mediaUrls);
        if (!ListUtils.isEmpty(idPhotos)) {
            dto.setIdPhotos(idPhotos
                    .stream()
                    .filter(file -> UploadType.IDENTITY_CARD.equals(file.getUploadType()))
                    .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                    .toList()
            );
        }

        return ResponseEntity.ok(dto);
    }

	/**
	 * Approve profile, that is change it's status to ACTIVE
	 *
	 * @param user Logged in user
	 * @param id Profile id to approve
	 * @return Updated profile
	 */
	@PutMapping
	public ResponseEntity<Object> status(@CurrentUser AuthUser user, @RequestParam Long id, @RequestParam Status status) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("");
		}

		var profile = crewService.findOne(id);
		profile.setStatus(status);
		profile = crewService.save(profile);
		return ResponseEntity.ok(TransformCrew.toListingDtoMin(profile));
	}
}
