package com.skippit.rest.listings;

import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.listing.SkippersListingFacade;
import com.skippit.validation.groups.product.crew.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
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
            @RequestBody @Validated(CrewEditBioValidation.class) CrewListingDto dto
    ) {
        logger.info("Edit crew bio, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editBio(id, authUser.getId(), dto.getBio());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/languages")
    public void editLanguages(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Validated(CrewEditLanguagesValidation.class) CrewListingDto dto
    ) {
        logger.info("Edit crew languages, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editLanguages(id, authUser.getId(), dto.getLanguages());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/regions")
    public void editRegions(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Validated(CrewEditRegionsValidation.class) CrewListingDto dto
    ) {
        logger.info("Edit crew working areas, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editRegions(id, authUser.getId(), dto.getRegions());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/tags")
    public void editTags(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody CrewListingDto dto
    ) {
        logger.info("Edit crew tags, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editTags(id, authUser.getId(), dto.getTags());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/phone")
    public void editPhone(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Validated(CrewEditPhoneValidation.class) CrewListingDto dto
    ) {
        logger.info("Edit crew phone, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editPhone(id, authUser.getId(), dto.getPhone());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/birth")
    public void editBirth(
            @CurrentUser AuthUser authUser,
            @PathVariable Long id,
            @RequestBody @Validated(CrewEditBirthdateValidation.class) CrewListingDto dto
    ) {
        logger.info("Edit crew birthdate, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editBirth(id, authUser.getId(), dto.getBirthday());
        if (!didSave) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
