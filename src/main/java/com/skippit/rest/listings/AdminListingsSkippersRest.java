package com.skippit.rest.listings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.skipper.SkipperListingDto;
import com.skippit.dto.product.skipper.SkipperListingSummaryResponse;
import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.file.SkippitFileService;
import com.skippit.service.product.skipper.SkipperService;
import com.skippit.transform.TransformFile;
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

    private final SkipperService skipperService;
    private final SkippitFileService fileService;

    public AdminListingsSkippersRest(SkipperService skipperService, SkippitFileService fileService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.skipperService = skipperService;
        this.fileService = fileService;
    }

    @GetMapping
    public List<SkipperListingSummaryResponse> get() {
        logger.info("Admin: Fetching all skippers");

        return skipperService.findAllSummaries();
    }

    @GetMapping("/{skipperId}")
    public SkipperListingDto get(@PathVariable Long skipperId) {
        SkipperListingDto dto = skipperService.findAdminListing(skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<SkippitFile> idPhotos = fileService.findIdPhotos(skipperId);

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
    public SkipperListingSummaryResponse status(@RequestParam Long id, @RequestParam Status status) {
        return skipperService.changeStatus(id, status)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
