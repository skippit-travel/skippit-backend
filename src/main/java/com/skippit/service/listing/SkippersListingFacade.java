package com.skippit.service.listing;

import tools.jackson.databind.node.JsonNodeFactory;
import com.skippit.service.file.storage.MediaUrls;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import com.skippit.dto.availability.AvailabilityDto;
import com.skippit.dto.availability.AvailabilityResponse;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.dto.general.TagDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.product.skipper.SkipperListingDto;
import com.skippit.dto.product.skipper.SkipperListingTeaserResponse;
import com.skippit.dto.product.skipper.SkipperQualificationResponse;
import com.skippit.dto.product.skipper.PhoneDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.language.Language;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.product.skipper.SkipperStep;
import com.skippit.model.product.skipper.assoc.SkipperQualificationAssoc;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.security.model.AuthUser;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.service.file.UploadFacade;
import com.skippit.service.product.skipper.SkipperService;
import com.skippit.service.settings.CompanyDetailsService;
import com.skippit.service.user.UserFacade;
import com.skippit.transform.TransformAvailability;
import com.skippit.transform.TransformPhone;
import com.skippit.transform.general.TransformTag;
import com.skippit.transform.location.TransformLocation;
import com.skippit.transform.product.skipper.TransformSkipper;
import com.skippit.transform.product.skipper.TransformQualification;
import com.skippit.transform.settings.TransformCompanyDetails;
import com.skippit.utils.ActiveTimezones;
import com.skippit.validation.groups.product.skipper.*;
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
    private final AvailabilityService availabilityService;
    private final CompanyDetailsService companyDetailsService;
    private final JsonMapper jsonMapper;
    private final TransactionTemplate transaction;

    public SkippersListingFacade(
            Validator validator,
            UserFacade userFacade,
            SkipperService skipperService,
            UploadFacade uploadFacade,
            AvailabilityService availabilityService,
            CompanyDetailsService companyDetailsService,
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
        this.availabilityService = availabilityService;
        this.companyDetailsService = companyDetailsService;
    }

    public boolean isOwner(AuthUser user, Long skipperId) {
        return skipperService.isOwner(user, skipperId);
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
    public SkipperListingDto getListing(Long userId, Long skipperId) {
        Skipper skipper = skipperService.findByUserAndSkipper(userId, skipperId)
                .orElseGet(() -> TransformSkipper.getNew(userFacade.getUser(userId)));
        return TransformSkipper.toListingDto(skipper, mediaUrls);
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
    public Optional<SkipperListingDto> saveDraft(Long userId, Long skipperId, SkipperListingDto dto) {
        var skipperOld = skipperService.findByUserAndSkipper(userId, skipperId)
                .orElse(null);

        if (skipperOld == null || !Status.DRAFT.equals(skipperOld.getStatus())) {
            return Optional.empty();
        }

        userFacade.updateName(userId, dto.getFirstName(), dto.getLastName());

        CompanyDetails company = null;
        if (dto.getCompany() != null) {
            CompanyDetails companyFromDB = null;
            if (dto.getCompany().getId() != null) {
                companyFromDB = companyDetailsService.findOneByIdAndUserId(dto.getCompany().getId(), userId).orElse(null);
                if (companyFromDB == null) {
                    return Optional.empty();
                }
            }

            if (companyFromDB == null || Status.DRAFT.equals(companyFromDB.getStatus())) {
                company = TransformCompanyDetails.fromDto(dto.getCompany(), skipperOld.getUser());
                company = companyDetailsService.save(company);
            }
            else if (Status.ACTIVE.equals(companyFromDB.getStatus())) {
                company = TransformCompanyDetails.get(dto.getCompany().getId());
            }
        }

        var skipper = TransformSkipper.copyFromDto(dto, skipperOld, company);
        skipper = skipperService.save(skipper);
        logger.info("Update skipper with id: {}", skipper.getId());

        return Optional.of(TransformSkipper.toListingDto(skipper, mediaUrls));
    }

    public ObjectNode submitForReview(
            Long userId,
            Long skipperId,
            MultipartFile frontFile,
            String frontMeta,
            MultipartFile backFile,
            String backMeta
    ) throws IOException {
        SkipperListingDto values = transaction.execute(status -> findDraft(userId, skipperId)
                .map(skipper -> TransformSkipper.toListingDto(skipper, mediaUrls))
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
            Skipper skipper = findDraft(userId, skipperId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
            CompanyDetails company = skipper.getCompany();
            if (company != null && Status.DRAFT.equals(company.getStatus())) {
                company.setStatus(Status.ACTIVE);
                companyDetailsService.save(company);
            }

            skipper.setStatus(Status.PENDING);
            skipper.getFiles().add(frontSkippitFile);
            skipper.getFiles().add(backSkippitFile);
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
        if (findDraft(userId, skipperId).isEmpty()) {
            return List.of();
        }

        MediaMetadata mediaMeta = jsonMapper.readValue(meta, MediaMetadata.class);

        SkippitFile skippitFile = uploadFacade.upload(skipperId, UploadType.QUALIFICATION, file, mediaMeta);

        return transaction.execute(status -> {
            Skipper skipperOld = findDraft(userId, skipperId)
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
        var skipper = skipperService.findByUserAndSkipper(userId, skipperId)
                .orElse(null);

        if (skipper == null || !Status.DRAFT.equals(skipper.getStatus())) {
            return;
        }

        skipper.setQualifications(
            skipper.getQualifications()
                .stream()
                .filter(qualification -> !qualification.getId().equals(id))
                .collect(Collectors.toSet())
        );
        skipperService.save(skipper);
    }

    public void addCompany(Long skipperId, CompanyDetails company) {
        Skipper skipper = skipperService.findById(skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        skipper.setStep(SkipperStep.STEP_4);
        skipper.setCompany(company);
        skipperService.save(skipper);
    }

    public void changeStatus(Long userId, Long skipperId, Status status) {
        Skipper skipper = skipperService.findByUserAndSkipper(userId, skipperId)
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

    public void deleteFutureAvailabilityDates(Long userId, Long skipperId) {
        availabilityService.deleteFutureDatesByProduct(findOwnedSkipper(userId, skipperId).getId(), ActiveTimezones.EUROPE_ATHENS);
    }

    private Optional<Skipper> findDraft(Long userId, Long skipperId) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .filter(skipper -> Status.DRAFT.equals(skipper.getStatus()));
    }

    private Skipper findOwnedSkipper(Long userId, Long skipperId) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public boolean delete(Long skipperId, Long userId) {
        return skipperService.deleteSkipper(skipperId, userId) > 0;
    }

    public boolean editBio(Long skipperId, Long userId, String bio) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .map(skipper -> {
                    skipper.setBio(bio.trim());
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    public boolean editLanguages(Long skipperId, Long userId, List<Language> languages) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .map(skipper -> {
                    skipper.setLanguages(new HashSet<>(languages));
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    public boolean editRegions(Long skipperId, Long userId, List<RegionDto> regions) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .map(skipper -> {
                    skipper.setRegions(
                        regions
                            .stream()
                            .map(TransformLocation::fromDto)
                            .collect(Collectors.toSet())
                    );
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    public boolean editTags(Long skipperId, Long userId, List<TagDto> tags) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .map(skipper -> {
                    skipper.setTags(
                        tags
                            .stream()
                            .map(TransformTag::fromDto)
                            .collect(Collectors.toSet())
                    );
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    public boolean editPhone(Long skipperId, Long userId, PhoneDto phone) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .map(skipper -> {
                    skipper.setPhone(TransformPhone.fromDto(phone));
                    return skipperService.save(skipper);
                })
                .isPresent();
    }

    public boolean editBirth(Long skipperId, Long userId, LocalDate birth) {
        return skipperService.findByUserAndSkipper(userId, skipperId)
                .map(skipper -> {
                    skipper.setBirthday(birth);
                    return skipperService.save(skipper);
                })
                .isPresent();
    }
}
