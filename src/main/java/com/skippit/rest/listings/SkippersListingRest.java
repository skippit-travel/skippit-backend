package com.skippit.rest.listings;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.skippit.service.file.storage.MediaUrls;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.dto.product.crew.CrewListingTeaserDto;
import com.skippit.dto.product.crew.CrewQualificationDto;
import com.skippit.model.base.Status;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.assoc.CrewQualificationAssoc;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.listing.SkippersListingFacade;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.transform.product.crew.TransformCrewQualification;
import com.skippit.utils.RepositoryUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping(value = "/api/business/listings/skippers")
public class SkippersListingRest {
    private static final Set<String> USER_SETTABLE_STATUSES = Set.of(Status.ACTIVE.name(), Status.HIDDEN.name());
    private final MediaUrls mediaUrls;

    private final Logger logger = LoggerFactory.getLogger(SkippersListingRest.class);

    private final SkippersListingFacade skippersListingFacade;

    public SkippersListingRest(SkippersListingFacade skippersListingFacade, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.skippersListingFacade = skippersListingFacade;
    }

    @GetMapping
    public Page<CrewListingTeaserDto> getListings(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return skippersListingFacade.getListings(user.getId(), pageable);
    }

    @PostMapping
    public ObjectNode create(@CurrentUser AuthUser user) {
        return skippersListingFacade.createDraft(user.getId())
            .map(crew -> JsonNodeFactory.instance.objectNode()
                .put("id", crew.getId())
            )
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
    }

    @GetMapping("/{crewId}")
    public ObjectNode get(@CurrentUser AuthUser user, @PathVariable Long crewId) {
        Crew crew = skippersListingFacade.get(user.getId(), crewId);
        CrewListingDto values = TransformCrew.toListingDto(crew, mediaUrls);
        ObjectNode errors = skippersListingFacade.validate(values);
        return JsonNodeFactory.instance.objectNode()
                .putPOJO("values", values)
                .putPOJO("errors", errors);
    }

    @PutMapping("/{crewId}")
    public ObjectNode saveDraft(
            @CurrentUser AuthUser authUser,
            @PathVariable Long crewId,
            @RequestBody CrewListingDto dto
    ) {
        logger.info("Save profile, user id: {}", authUser.getId());
        return skippersListingFacade.saveDraft(authUser.getId(), crewId, dto)
            .map(mediaItem -> TransformCrew.toListingDto(mediaItem, mediaUrls))
            .map(values -> {
                ObjectNode errors = skippersListingFacade.validate(values);
                return JsonNodeFactory.instance.objectNode()
                    .putPOJO("values", values)
                    .putPOJO("errors", errors);
            })
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/{crewId}")
    public ResponseEntity<ObjectNode> submitForReview(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestParam MultipartFile frontFile,
            @RequestParam(required = false) String frontMeta,
            @RequestParam MultipartFile backFile,
            @RequestParam(required = false) String backMeta
    ) throws IOException {
        logger.info("Upload crew ID, user id: {}", user.getId());
        ObjectNode errors = skippersListingFacade.submitForReview(user.getId(), crewId, frontFile, frontMeta, backFile, backMeta);
        if (!errors.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_ACCEPTABLE)
                    .body(errors);
        }
        return ResponseEntity
                .ok()
                .build();
    }

    @GetMapping("/{skipperId}/name")
    public String getName(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        return skippersListingFacade.getName(user.getId(), skipperId);
    }

    @PostMapping("/{crewId}/qualifications")
    public List<CrewQualificationDto> addQualification(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) String meta,
            @RequestParam(required = false) String other,
            @RequestParam(required = false) Long qualification
    ) throws IOException {
        Set<CrewQualificationAssoc> qualifications = skippersListingFacade.addQualification(user.getId(), crewId, file, meta, qualification, other);
        return qualifications.stream()
                .map(mediaItem -> TransformCrewQualification.toDto(mediaItem, mediaUrls))
                .toList();
    }

    @DeleteMapping("/{crewId}/qualifications/{id}")
    public void deleteQualification(@CurrentUser AuthUser user, @PathVariable Long crewId, @PathVariable Long id) {
        skippersListingFacade.deleteQualification(user.getId(), crewId, id);
    }

    @GetMapping("/{skipperId}/status")
    public Status getStatus(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        return skippersListingFacade.getStatus(user.getId(), skipperId);
    }

    @PutMapping("/{crewId}/status")
    public void changeStatus(@CurrentUser AuthUser user, @PathVariable Long crewId, @RequestBody ObjectNode body) {
        Status status = Optional.ofNullable(body.get("status"))
                .map(JsonNode::asText)
                .filter(USER_SETTABLE_STATUSES::contains)
                .map(Status::valueOf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        skippersListingFacade.changeStatus(user.getId(), crewId, status);
    }

    @DeleteMapping("/{skipperId}")
    public void delete(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        if (!skippersListingFacade.delete(skipperId, user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
