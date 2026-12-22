package com.skippit.listing;

import tools.jackson.databind.node.JsonNodeFactory;
import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.AvailabilityDto;
import com.skippit.availability.AvailabilityResponse;
import com.skippit.availability.AvailabilityService;
import com.skippit.availability.TransformAvailability;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.EntityRef;
import com.skippit.common.PhoneDto;
import com.skippit.common.Status;
import com.skippit.common.TransformPhone;
import com.skippit.company.CompanyDetails;
import com.skippit.company.CompanyDetailsService;
import com.skippit.company.TransformCompanyDetails;
import com.skippit.location.GeographyService;
import com.skippit.reference.TransformLanguage;
import com.skippit.reference.TransformQualification;
import com.skippit.reference.TransformTag;
import com.skippit.skipper.AreaPurpose;
import com.skippit.skipper.Skipper;
import com.skippit.skipper.SkipperQualificationAssoc;
import com.skippit.skipper.SkipperQualificationResponse;
import com.skippit.skipper.SkipperService;
import com.skippit.skipper.SkipperStep;
import com.skippit.skipper.TransformSkipper;
import com.skippit.storage.MediaMetadata;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.SkippitFile;
import com.skippit.storage.SkippitFileService;
import com.skippit.storage.UploadFacade;
import com.skippit.storage.UploadType;
import com.skippit.user.UserFacade;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SkippersListingFacade {
    private static final Map<SkipperStep, Class<?>> STEP_GROUPS = new EnumMap<>(Map.of(
            SkipperStep.STEP_1, SkipperCreateStep1Validation.class,
            SkipperStep.STEP_2, SkipperCreateStep2Validation.class,
            SkipperStep.STEP_3, SkipperCreateStep3Validation.class,
            SkipperStep.STEP_4, SkipperCreateStep4Validation.class
    ));

    private final MediaUrls mediaUrls;

    private final Logger logger = LoggerFactory.getLogger(SkippersListingFacade.class);

    private final Validator validator;
    private final UserFacade userFacade;
    private final SkipperService skipperService;
    private final UploadFacade uploadFacade;
    private final SkippitFileService skippitFileService;
    private final AvailabilityService availabilityService;
    private final CompanyDetailsService companyDetailsService;
    private final GeographyService geographyService;
    private final JsonMapper jsonMapper;
    private final TransactionTemplate transaction;

    public SkippersListingFacade(
            Validator validator,
            UserFacade userFacade,
            SkipperService skipperService,
            UploadFacade uploadFacade,
            SkippitFileService skippitFileService,
            AvailabilityService availabilityService,
            CompanyDetailsService companyDetailsService,
            GeographyService geographyService,
            MediaUrls mediaUrls,
            JsonMapper jsonMapper,
            TransactionTemplate transaction
    ) {
        this.mediaUrls = mediaUrls;
        this.jsonMapper = jsonMapper;
        this.transaction = transaction;
        this.validator = validator;
        this.userFacade = userFacade;
        this.skipperService = skipperService;
        this.uploadFacade = uploadFacade;
        this.skippitFileService = skippitFileService;
        this.availabilityService = availabilityService;
        this.companyDetailsService = companyDetailsService;
        this.geographyService = geographyService;
    }

    public Status getStatus(Long userId, Long skipperId) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN))
                .getStatus();
    }

    @Transactional(readOnly = true)
    public String getName(Long userId, Long skipperId) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN))
                .getName();
    }

    @Transactional(readOnly = true)
    public SkipperListingDto getListing(Long userId, Long skipperId, Locale locale) {
        Skipper skipper = skipperService.findByUserAndSkipper(userId, skipperId)
                .orElseGet(() -> TransformSkipper.getNew(userFacade.getUser(userId)));
        return TransformSkipper.toListingDto(skipper, mediaUrls, geographyService.tree(), locale);
    }

    @Transactional(readOnly = true)
    public Page<SkipperListingTeaserResponse> getListings(Long userId, Pageable pageable) {
        return skipperService.findAllByUser(userId, pageable)
                .map(skipper -> SkipperListingTeaserResponse.from(skipper, mediaUrls));
    }

    public ObjectNode validate(SkipperListingDto dto) {
        if (dto == null) return null;
        return validateUpTo(dto, dto.getStep());
    }

    private ObjectNode validateUpTo(SkipperListingDto dto, SkipperStep lastStep) {
        var errors = JsonNodeFactory.instance.objectNode();
        int stepOrder = lastStep == null ? 0 : lastStep.getOrder();
        if (stepOrder >= SkipperStep.STEP_1.getOrder()) {
            putViolations(errors, "types", dto, SkipperCreateTypeValidation.class);
        }
        STEP_GROUPS.forEach((step, group) -> {
            if (stepOrder >= step.getOrder()) {
                putViolations(errors, step.toString(), dto, group);
            }
        });
        return errors;
    }

    private void putViolations(ObjectNode errors, String key, SkipperListingDto dto, Class<?> group) {
        var violations = JsonNodeFactory.instance.objectNode();
        validator.validate(dto, group)
                .forEach(violation -> violations.put(violation.getPropertyPath().toString(), violation.getMessageTemplate()));
        if (!violations.isEmpty()) errors.set(key, violations);
    }

    @Transactional
    public Optional<Skipper> createDraft(Long userId) {
        if (skipperService.findAllByUserCount(userId) > 0) {
            return Optional.empty();
        }
        return userFacade.convertToBusiness(userId)
            .map(TransformSkipper::getNew)
            .map(skipperService::save)
            .map(skipper -> {
                skipper.setAvailability(availabilityService.save(TransformAvailability.get(skipper)));
                return skipper;
            });
    }

    @Transactional
    public Optional<SkipperListingDto> saveDraft(Long userId, Long skipperId, SkipperDraftDto dto, Locale locale) {
        var skipperOld = lockEditable(userId, skipperId)
                .orElse(null);

        if (skipperOld == null) {
            return Optional.empty();
        }

        userFacade.updateName(userId, dto.firstName(), dto.lastName());

        CompanyDetails company = null;
        if (dto.company() != null) {
            CompanyDetails companyFromDB = null;
            if (dto.company().getId() != null) {
                companyFromDB = companyDetailsService.findOneByIdAndUserId(dto.company().getId(), userId).orElse(null);
                if (companyFromDB == null) {
                    return Optional.empty();
                }
            }

            if (companyFromDB == null || Status.DRAFT.equals(companyFromDB.getStatus())) {
                SkippitFile logo = companyFromDB == null ? null : companyFromDB.getLogo();
                company = TransformCompanyDetails.fromDto(dto.company().getId(), dto.company(), skipperOld.getUser(), logo);
                company = companyDetailsService.save(company);
            }
            else if (Status.ACTIVE.equals(companyFromDB.getStatus())) {
                company = TransformCompanyDetails.get(dto.company().getId());
            }
        }

        var skipper = TransformSkipper.copyFromDto(dto, skipperOld, company);
        skipper = skipperService.save(skipper);
        if (dto.departureAreas() != null) skipperService.replaceAreas(skipper, AreaPurpose.DEPARTURE, dto.departureAreas());
        if (dto.cruisingAreas() != null) skipperService.replaceAreas(skipper, AreaPurpose.CRUISING, dto.cruisingAreas());
        logger.info("Update skipper with id: {}", skipper.getId());

        return Optional.of(TransformSkipper.toListingDto(skipper, mediaUrls, geographyService.tree(), locale));
    }

    public ObjectNode submitForReview(
            Long userId,
            Long skipperId,
            MultipartFile frontFile,
            String frontMeta,
            MultipartFile backFile,
            String backMeta
    ) throws IOException {
        SkipperListingDto values = transaction.execute(status -> findEditable(userId, skipperId)
                .map(skipper -> TransformSkipper.toListingDto(skipper, mediaUrls, geographyService.tree(), Locale.ENGLISH))
                .orElse(null));

        if (values == null) {
            return JsonNodeFactory.instance.objectNode()
                    .put("status", "wrong state of status");
        }

        ObjectNode errors = validateUpTo(values, SkipperStep.STEP_4);
        if (!errors.isEmpty()) return errors;

        MediaMetadata frontMediaMeta = jsonMapper.readValue(frontMeta, MediaMetadata.class);
        MediaMetadata backMediaMeta = jsonMapper.readValue(backMeta, MediaMetadata.class);
        SkippitFile frontSkippitFile = uploadFacade.upload(skipperId, UploadType.IDENTITY_CARD, frontFile, frontMediaMeta);
        SkippitFile backSkippitFile = uploadFacade.upload(skipperId, UploadType.IDENTITY_CARD, backFile, backMediaMeta);

        transaction.executeWithoutResult(status -> {
            Skipper skipper = lockEditable(userId, skipperId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
            CompanyDetails company = skipper.getCompany();
            if (company != null && Status.DRAFT.equals(company.getStatus())) {
                company.setStatus(Status.ACTIVE);
                companyDetailsService.save(company);
            }

            skipper.setStatus(Status.PENDING);
            skipper.setRejectionReason(null);
            skippitFileService.submitIdPhotos(skipperId, List.of(frontSkippitFile, backSkippitFile));
            skipperService.save(skipper);
        });

        return errors;
    }

    public List<SkipperQualificationResponse> addQualification(
            Long userId,
            Long skipperId,
            MultipartFile file,
            String meta,
            Long qualification,
            String other
    ) throws IOException {
        if (findEditable(userId, skipperId).isEmpty()) {
            return List.of();
        }

        MediaMetadata mediaMeta = jsonMapper.readValue(meta, MediaMetadata.class);

        SkippitFile skippitFile = uploadFacade.upload(skipperId, UploadType.QUALIFICATION, file, mediaMeta);

        return transaction.execute(status -> {
            Skipper skipperOld = lockEditable(userId, skipperId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
            skipperOld.getQualifications()
                .add(
                    SkipperQualificationAssoc.builder()
                        .skipper(skipperOld)
                        .qualification(TransformQualification.get(qualification))
                        .other(other)
                        .photo(skippitFile)
                        .build()
                );
            skipperOld = skipperService.save(skipperOld);

            return skipperOld.getQualifications()
                    .stream()
                    .map(assoc -> SkipperQualificationResponse.from(assoc, mediaUrls))
                    .toList();
        });
    }

    @Transactional
    public void deleteQualification(Long userId, Long skipperId, Long id) {
        var skipper = lockEditable(userId, skipperId)
                .orElse(null);

        if (skipper == null) {
            return;
        }

        skipper.getQualifications().removeIf(qualification -> qualification.getId().equals(id));
        skipperService.save(skipper);
    }

    @Transactional(readOnly = true)
    public void requireEditable(Long userId, Long skipperId) {
        if (!isEditable(findOwnedSkipper(userId, skipperId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    @Transactional
    public void addCompany(Long userId, Long skipperId, CompanyDetails company) {
        Skipper skipper = lockEditable(userId, skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
        skipper.setStep(SkipperStep.STEP_4);
        skipper.setCompany(company);
        skipperService.save(skipper);
    }

    @Transactional
    public void changeStatus(Long userId, Long skipperId, Status status) {
        Skipper skipper = lockOwned(userId, skipperId)
                .filter(found -> found.anyStatus(Status.ACTIVE, Status.HIDDEN))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        skipper.setStatus(status);
        skipperService.save(skipper);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long userId, Long skipperId) {
        var availability = Optional.ofNullable(findOwnedSkipper(userId, skipperId).getAvailability())
                .orElseGet(Availability::new);
        return AvailabilityResponse.from(availability, ActiveTimezones.EUROPE_ATHENS);
    }

    public Availability saveAvailabilityOptions(Long userId, Long skipperId, AvailabilityDto dto) {
        Skipper skipper = findOwnedSkipper(userId, skipperId);
        Availability availability = Optional.ofNullable(skipper.getAvailability())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(skipper)));
        TransformAvailability.copyOptionsFromDto(availability, dto);
        return availabilityService.save(availability);
    }

    public List<AvailabilityDate> replaceAvailabilityDates(Long userId, Long skipperId, LocalDate startDate, LocalDate endDate, Integer amount, Integer discount) {
        return availabilityService.replaceDates(findOwnedSkipper(userId, skipperId), startDate, endDate, amount, discount);
    }

    public void deleteAvailabilityDates(Long userId, Long skipperId, LocalDate startDate, LocalDate endDate) {
        availabilityService.deleteDates(findOwnedSkipper(userId, skipperId).getId(), startDate, endDate);
    }

    public void deleteFutureAvailabilityDates(Long userId, Long skipperId) {
        availabilityService.deleteFutureDatesByProduct(findOwnedSkipper(userId, skipperId).getId(), ActiveTimezones.EUROPE_ATHENS);
    }

    private Optional<Skipper> findEditable(Long userId, Long skipperId) {
        return skipperService.findByUserAndSkipper(userId, skipperId).filter(this::isEditable);
    }

    private Optional<Skipper> lockEditable(Long userId, Long skipperId) {
        return lockOwned(userId, skipperId).filter(this::isEditable);
    }

    private Optional<Skipper> lockOwned(Long userId, Long skipperId) {
        skipperService.lock(skipperId);
        return skipperService.findByUserAndSkipper(userId, skipperId);
    }

    private boolean isEditable(Skipper skipper) {
        return skipper.anyStatus(Status.DRAFT, Status.REJECTED);
    }

    private Skipper findOwnedSkipper(Long userId, Long skipperId) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public boolean delete(Long skipperId, Long userId) {
        return skipperService.deleteSkipper(skipperId, userId) > 0;
    }

    @Transactional
    public boolean editBio(Long skipperId, Long userId, String bio) {
        return lockOwned(userId, skipperId)
                .map(skipper -> {
                    skipper.setBio(bio.trim());
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    @Transactional
    public boolean editLanguages(Long skipperId, Long userId, List<EntityRef> languages) {
        return lockOwned(userId, skipperId)
                .map(skipper -> {
                    skipper.setLanguages(
                        languages
                            .stream()
                            .map(EntityRef::id)
                            .map(TransformLanguage::get)
                            .collect(Collectors.toSet())
                    );
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    @Transactional
    public boolean editAreas(Long skipperId, Long userId, AreaPurpose purpose, List<String> areas) {
        if (purpose == AreaPurpose.DEPARTURE && areas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one departure area is required");
        }
        return lockOwned(userId, skipperId)
                .map(skipper -> {
                    skipperService.replaceAreas(skipper, purpose, areas);
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    @Transactional
    public boolean editTags(Long skipperId, Long userId, List<EntityRef> tags) {
        return lockOwned(userId, skipperId)
                .map(skipper -> {
                    skipper.setTags(
                        tags
                            .stream()
                            .map(EntityRef::id)
                            .map(TransformTag::get)
                            .collect(Collectors.toSet())
                    );
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    @Transactional
    public boolean editPhone(Long skipperId, Long userId, PhoneDto phone) {
        return lockOwned(userId, skipperId)
                .map(skipper -> {
                    skipper.setPhone(TransformPhone.fromDto(phone));
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    @Transactional
    public boolean editBirth(Long skipperId, Long userId, LocalDate birth) {
        return lockOwned(userId, skipperId)
                .map(skipper -> {
                    skipper.setBirthday(birth);
                    return skipperService.save(skipper);
                })
                .isPresent();
    }
}
