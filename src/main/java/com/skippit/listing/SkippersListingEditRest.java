package com.skippit.listing;

import com.skippit.security.model.AuthUser;
import com.skippit.skipper.AreaPurpose;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value = "/api/business/listings/skippers/{id}")
public class SkippersListingEditRest {
    private final Logger logger = LoggerFactory.getLogger(SkippersListingEditRest.class);

    private final SkippersListingFacade skippersListingFacade;

    public SkippersListingEditRest(SkippersListingFacade skippersListingFacade) {
        this.skippersListingFacade = skippersListingFacade;
    }

    @PutMapping("/bio")
    public void editBio(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Valid SkipperBioEditDto dto
    ) {
        logger.info("Edit skipper bio, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editBio(id, authUser.getId(), dto.bio());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/languages")
    public void editLanguages(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Valid SkipperLanguagesEditDto dto
    ) {
        logger.info("Edit skipper languages, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editLanguages(id, authUser.getId(), dto.languages());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/departure-areas")
    public void editDepartureAreas(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Valid SkipperAreasEditDto dto
    ) {
        logger.info("Edit skipper departure areas, user id: {}", authUser.getId());
        if (!skippersListingFacade.editAreas(id, authUser.getId(), AreaPurpose.DEPARTURE, dto.areas())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/cruising-areas")
    public void editCruisingAreas(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Valid SkipperAreasEditDto dto
    ) {
        logger.info("Edit skipper cruising areas, user id: {}", authUser.getId());
        if (!skippersListingFacade.editAreas(id, authUser.getId(), AreaPurpose.CRUISING, dto.areas())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/tags")
    public void editTags(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Valid SkipperTagsEditDto dto
    ) {
        logger.info("Edit skipper tags, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editTags(id, authUser.getId(), dto.tags());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/phone")
    public void editPhone(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Valid SkipperPhoneEditDto dto
    ) {
        logger.info("Edit skipper phone, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editPhone(id, authUser.getId(), dto.phone());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/birth")
    public void editBirth(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Valid SkipperBirthEditDto dto
    ) {
        logger.info("Edit skipper birthdate, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editBirth(id, authUser.getId(), dto.birthday());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
