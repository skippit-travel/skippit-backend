package com.skippit.rest.listings;

import tools.jackson.databind.node.JsonNodeFactory;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.product.skipper.SkipperListingDto;
import com.skippit.dto.product.skipper.SkipperListingTeaserResponse;
import com.skippit.dto.product.skipper.SkipperQualificationResponse;
import com.skippit.model.base.Status;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.listing.SkippersListingFacade;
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

    private final Logger logger = LoggerFactory.getLogger(SkippersListingRest.class);

    private final SkippersListingFacade skippersListingFacade;

    public SkippersListingRest(SkippersListingFacade skippersListingFacade) {
        this.skippersListingFacade = skippersListingFacade;
    }

    @GetMapping
    public Page<SkipperListingTeaserResponse> getListings(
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
            .map(skipper -> JsonNodeFactory.instance.objectNode()
                .put("id", skipper.getId())
            )
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
    }

    @GetMapping("/{skipperId}")
    public ObjectNode get(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        SkipperListingDto values = skippersListingFacade.getListing(user.getId(), skipperId);
        ObjectNode errors = skippersListingFacade.validate(values);
        return JsonNodeFactory.instance.objectNode()
                .putPOJO("values", values)
                .putPOJO("errors", errors);
    }

    @PutMapping("/{skipperId}")
    public ObjectNode saveDraft(
            @CurrentUser AuthUser authUser,
            @PathVariable Long skipperId,
            @RequestBody SkipperListingDto dto
    ) {
        logger.info("Save profile, user id: {}", authUser.getId());
        return skippersListingFacade.saveDraft(authUser.getId(), skipperId, dto)
            .map(values -> {
                ObjectNode errors = skippersListingFacade.validate(values);
                return JsonNodeFactory.instance.objectNode()
                    .putPOJO("values", values)
                    .putPOJO("errors", errors);
            })
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/{skipperId}")
    public ResponseEntity<ObjectNode> submitForReview(
            @CurrentUser AuthUser user,
            @PathVariable Long skipperId,
            @RequestParam MultipartFile frontFile,
            @RequestParam(required = false) String frontMeta,
            @RequestParam MultipartFile backFile,
            @RequestParam(required = false) String backMeta
    ) throws IOException {
        logger.info("Upload skipper ID, user id: {}", user.getId());
        ObjectNode errors = skippersListingFacade.submitForReview(user.getId(), skipperId, frontFile, frontMeta, backFile, backMeta);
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

    @PostMapping("/{skipperId}/qualifications")
    public List<SkipperQualificationResponse> addQualification(
            @CurrentUser AuthUser user,
            @PathVariable Long skipperId,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) String meta,
            @RequestParam(required = false) String other,
            @RequestParam(required = false) Long qualification
    ) throws IOException {
        return skippersListingFacade.addQualification(user.getId(), skipperId, file, meta, qualification, other);
    }

    @DeleteMapping("/{skipperId}/qualifications/{id}")
    public void deleteQualification(@CurrentUser AuthUser user, @PathVariable Long skipperId, @PathVariable Long id) {
        skippersListingFacade.deleteQualification(user.getId(), skipperId, id);
    }

    @GetMapping("/{skipperId}/status")
    public Status getStatus(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        return skippersListingFacade.getStatus(user.getId(), skipperId);
    }

    @PutMapping("/{skipperId}/status")
    public void changeStatus(@CurrentUser AuthUser user, @PathVariable Long skipperId, @RequestBody ObjectNode body) {
        Status status = Optional.ofNullable(body.get("status"))
                .filter(JsonNode::isString)
                .map(JsonNode::asString)
                .filter(USER_SETTABLE_STATUSES::contains)
                .map(Status::valueOf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        skippersListingFacade.changeStatus(user.getId(), skipperId, status);
    }

    @DeleteMapping("/{skipperId}")
    public void delete(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        if (!skippersListingFacade.delete(skipperId, user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
