package com.skippit.yacht;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/business/listings/yachts")
public class OwnerYachtsRest {
    private final OwnerYachtService ownerYachtService;

    public OwnerYachtsRest(OwnerYachtService ownerYachtService) {
        this.ownerYachtService = ownerYachtService;
    }

    @GetMapping
    public List<OwnerYachtTeaserResponse> list(@CurrentUser AuthUser user) {
        return ownerYachtService.list(user.getId());
    }

    @GetMapping("/options")
    public OwnerYachtOptionsResponse options(@RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.options(locale);
    }

    @PostMapping
    public ListingRefResponse create(@CurrentUser AuthUser user) {
        return ownerYachtService.create(user.getId());
    }

    @GetMapping("/{yachtId}")
    public OwnerYachtResponse get(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.get(user.getId(), yachtId, locale);
    }

    @GetMapping("/{yachtId}/preview")
    public YachtDetailsResponse preview(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.preview(user.getId(), yachtId, locale);
    }

    @PutMapping("/{yachtId}")
    public OwnerYachtResponse saveDetails(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody @Valid OwnerYachtDetailsDto dto,
                                          @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.saveDetails(user.getId(), yachtId, dto, locale);
    }

    @DeleteMapping("/{yachtId}")
    public void delete(@CurrentUser AuthUser user, @PathVariable Long yachtId) {
        ownerYachtService.delete(user.getId(), yachtId);
    }

    @PutMapping("/{yachtId}/schedules")
    public OwnerYachtResponse saveSchedules(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody List<@Valid OwnerScheduleDto> dtos,
                                            @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.saveSchedules(user.getId(), yachtId, dtos, locale);
    }

    @PutMapping("/{yachtId}/rates")
    public OwnerYachtResponse saveRates(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody @Valid OwnerRatesDto dto,
                                        @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.saveRates(user.getId(), yachtId, dto, locale);
    }

    @DeleteMapping("/{yachtId}/rates")
    public OwnerYachtResponse deleteRates(@CurrentUser AuthUser user, @PathVariable Long yachtId,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                          @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.deleteRates(user.getId(), yachtId, from, to, locale);
    }

    @PutMapping("/{yachtId}/limits")
    public OwnerYachtResponse saveLimits(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody @Valid OwnerLimitsDto dto,
                                         @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.saveLimits(user.getId(), yachtId, dto, locale);
    }

    @PostMapping("/{yachtId}/blocks")
    public OwnerYachtResponse addBlock(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody @Valid OwnerBlockDto dto,
                                       @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.addBlock(user.getId(), yachtId, dto, locale);
    }

    @DeleteMapping("/{yachtId}/blocks/{blockId}")
    public OwnerYachtResponse deleteBlock(@CurrentUser AuthUser user, @PathVariable Long yachtId, @PathVariable Long blockId,
                                          @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.deleteBlock(user.getId(), yachtId, blockId, locale);
    }

    @PostMapping("/{yachtId}/photos")
    public OwnerYachtResponse addPhoto(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestParam("file") MultipartFile file,
                                       @RequestParam(defaultValue = "en") Locale locale) throws IOException {
        return ownerYachtService.addPhoto(user.getId(), yachtId, file, locale);
    }

    @PutMapping("/{yachtId}/photos")
    public OwnerYachtResponse orderPhotos(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody @Valid OwnerPhotoOrderDto dto,
                                          @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.orderPhotos(user.getId(), yachtId, dto, locale);
    }

    @DeleteMapping("/{yachtId}/photos/{photoId}")
    public OwnerYachtResponse deletePhoto(@CurrentUser AuthUser user, @PathVariable Long yachtId, @PathVariable Long photoId,
                                          @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.deletePhoto(user.getId(), yachtId, photoId, locale);
    }

    @DeleteMapping("/{yachtId}/remote-photos")
    public OwnerYachtResponse deleteRemotePhoto(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestParam String src,
                                                @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.deleteRemotePhoto(user.getId(), yachtId, src, locale);
    }

    @PutMapping("/{yachtId}/status")
    public OwnerYachtResponse changeStatus(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody @Valid OwnerStatusDto dto,
                                           @RequestParam(defaultValue = "en") Locale locale) {
        return ownerYachtService.changeStatus(user.getId(), yachtId, dto.status(), locale);
    }

    @PostMapping("/{yachtId}/identity")
    public OwnerReviewSummaryResponse proposeIdentity(@CurrentUser AuthUser user, @PathVariable Long yachtId, @RequestBody @Valid OwnerIdentityDto dto) {
        return ownerYachtService.proposeIdentity(user.getId(), yachtId, dto);
    }
}
