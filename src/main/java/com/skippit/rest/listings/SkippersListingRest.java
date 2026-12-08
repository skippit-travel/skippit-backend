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

import java.io.IOException;
import java.io.Serializable;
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
    public ResponseEntity<Page<CrewListingTeaserDto>> getListings(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return ResponseEntity.ok(skippersListingFacade.getListings(user.getId(), pageable));
    }

    @PostMapping
    public ResponseEntity<ObjectNode> create(@CurrentUser AuthUser user) {
        return skippersListingFacade.createDraft(user.getId())
            .map(crew -> JsonNodeFactory.instance.objectNode()
                .put("id", crew.getId())
            )
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
    }

    @GetMapping("/{crewId}")
    public ResponseEntity<ObjectNode> get(@CurrentUser AuthUser user, @PathVariable Long crewId) {
        Crew crew = skippersListingFacade.get(user.getId(), crewId);
        CrewListingDto values = TransformCrew.toListingDto(crew, mediaUrls);
        ObjectNode errors = skippersListingFacade.validate(values);
        return ResponseEntity.ok(
            JsonNodeFactory.instance.objectNode()
                .putPOJO("values", values)
                .putPOJO("errors", errors)
        );
    }

    @PutMapping("/{crewId}")
    public ResponseEntity<ObjectNode> saveDraft(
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
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{crewId}")
    public ResponseEntity<ObjectNode> submitForReview(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestParam MultipartFile frontFile,
            @RequestParam(required = false) String frontMeta,
            @RequestParam MultipartFile backFile,
            @RequestParam(required = false) String backMeta
    ) {
        logger.info("Upload crew ID, user id: {}", user.getId());
        try {
            ObjectNode errors = skippersListingFacade.submitForReview(user.getId(), crewId, frontFile, frontMeta, backFile, backMeta);
            if (!errors.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NOT_ACCEPTABLE)
                        .body(errors);
            }
        }
        catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
        return ResponseEntity
                .ok()
                .build();
    }

    @GetMapping("/{skipperId}/name")
    public ResponseEntity<String> getName(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        if (!skippersListingFacade.isOwner(user, skipperId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var name = skippersListingFacade.getName(user.getId(), skipperId);
        return ResponseEntity.ok(name);
    }

    @PostMapping("/{crewId}/qualifications")
    public ResponseEntity<List<CrewQualificationDto>> addQualification(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) String meta,
            @RequestParam(required = false) String other,
            @RequestParam(required = false) Long qualification
    ) throws IOException {
        Set<CrewQualificationAssoc> qualifications = skippersListingFacade.addQualification(user.getId(), crewId, file, meta, qualification, other);
        return ResponseEntity.ok(
            qualifications.stream()
                .map(mediaItem -> TransformCrewQualification.toDto(mediaItem, mediaUrls))
                .toList()
        );
    }

    @DeleteMapping("/{crewId}/qualifications/{id}")
    public ResponseEntity<Serializable> deleteQualification(@CurrentUser AuthUser user, @PathVariable Long crewId, @PathVariable Long id) {
        skippersListingFacade.deleteQualification(user.getId(), crewId, id);
        return ResponseEntity
                .ok()
                .build();
    }

    @GetMapping("/{skipperId}/status")
    public ResponseEntity<Status> getStatus(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        if (!skippersListingFacade.isOwner(user, skipperId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var status = skippersListingFacade.getStatus(user.getId(), skipperId);
        return ResponseEntity.ok(status);
    }

    @PutMapping("/{crewId}/status")
    public ResponseEntity<Void> changeStatus(@CurrentUser AuthUser user, @PathVariable Long crewId, @RequestBody ObjectNode body) {
        Status status = Optional.ofNullable(body.get("status"))
                .map(JsonNode::asText)
                .filter(USER_SETTABLE_STATUSES::contains)
                .map(Status::valueOf)
                .orElse(null);
        if (status == null) {
            return ResponseEntity.badRequest().build();
        }
        Crew crew = skippersListingFacade.get(user.getId(), crewId);
        if (!Status.ACTIVE.equals(crew.getStatus()) && !Status.HIDDEN.equals(crew.getStatus())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        boolean result = skippersListingFacade.changeStatus(user.getId(), crewId, status);
        if (!result) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{skipperId}")
    public ResponseEntity<Void> delete(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        boolean result = skippersListingFacade.delete(skipperId, user.getId());
        if (!result) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }
}
