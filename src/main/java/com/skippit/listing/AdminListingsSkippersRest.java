package com.skippit.listing;

import com.skippit.common.ListUtils;
import com.skippit.common.Status;
import com.skippit.skipper.SkipperService;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.SkippitFile;
import com.skippit.storage.SkippitFileService;
import com.skippit.storage.TransformFile;
import com.skippit.storage.UploadType;

import jakarta.validation.Valid;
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
        List<SkippitFile> idPhotos = fileService.findLatestIdPhotos(skipperId);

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

    @PutMapping("/{skipperId}/status")
    public SkipperListingSummaryResponse status(@PathVariable Long skipperId, @RequestParam Status status) {
        return skipperService.changeStatus(skipperId, status)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{skipperId}/reject")
    public SkipperListingSummaryResponse reject(@PathVariable Long skipperId, @RequestBody @Valid SkipperRejectDto dto) {
        return skipperService.reject(skipperId, dto.reason());
    }
}
