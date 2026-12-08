package com.skippit.rest.listings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.dto.product.crew.CrewListingSummaryResponse;
import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.product.crew.Crew;
import com.skippit.service.file.SkippitFileService;
import com.skippit.service.product.crew.CrewService;
import com.skippit.transform.TransformFile;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/listings/skippers")
public class AdminListingsSkippersRest {
    private final MediaUrls mediaUrls;

    private final Logger logger = LoggerFactory.getLogger(AdminListingsSkippersRest.class);

    private final CrewService crewService;
    private final SkippitFileService fileService;

    public AdminListingsSkippersRest(CrewService crewService, SkippitFileService fileService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.crewService = crewService;
        this.fileService = fileService;
    }

    @GetMapping
    public List<CrewListingSummaryResponse> get() {
        logger.info("Admin: Fetching all crew");

        return crewService.findAll()
                .stream()
                .map(CrewListingSummaryResponse::from)
                .toList();
    }

    @GetMapping("/{skipperId}")
    public CrewListingDto get(@PathVariable Long skipperId) {
        Crew crew = crewService.findById(skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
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

        return dto;
    }

    @PutMapping
    public CrewListingSummaryResponse status(@RequestParam Long id, @RequestParam Status status) {
        var profile = crewService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        profile.setStatus(status);
        profile = crewService.save(profile);
        return CrewListingSummaryResponse.from(profile);
    }
}
