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
    private final SkipperService crewService;
    private final UploadFacade uploadFacade;
    private final AvailabilityService availabilityService;
    private final CompanyDetailsService companyDetailsService;
    private final JsonMapper jsonMapper;
    private final TransactionTemplate transaction;

    public SkippersListingFacade(
            Validator validator,
            UserFacade userFacade,
            SkipperService crewService,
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
        this.crewService = crewService;
        this.uploadFacade = uploadFacade;
        this.availabilityService = availabilityService;
        this.companyDetailsService = companyDetailsService;
    }

    public boolean isOwner(AuthUser user, Long skipperId) {
        return crewService.isOwner(user, skipperId);
    }

    public Status getStatus(Long userId, Long crewId) {
        return crewService.findByUserAndCrew(userId, crewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN))
                .getStatus();
    }

    @Transactional(readOnly = true)
    public String getName(Long userId, Long skipperId) {
        return crewService.findByUserAndCrew(userId, skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN))
                .getName();
    }

    @Transactional(readOnly = true)
    public SkipperListingDto getListing(Long userId, Long crewId) {
        Skipper crew = crewService.findByUserAndCrew(userId, crewId)
                .orElseGet(() -> TransformSkipper.getNew(userFacade.getUser(userId)));
        return TransformSkipper.toListingDto(crew, mediaUrls);
    }

    @Transactional(readOnly = true)
    public Page<SkipperListingTeaserResponse> getListings(Long userId, Pageable pageable) {
        return crewService.findAllByUser(userId, pageable)
                .map(crew -> SkipperListingTeaserResponse.from(crew, mediaUrls));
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
        if (crewService.findAllByUserCount(userId) > 0) {
            return Optional.empty();
        }
        return userFacade.convertToBusiness(userId)
            .map(TransformSkipper::getNew)
            .map(crewService::save)
            .map(skipper -> {
                skipper.setAvailability(availabilityService.save(TransformAvailability.get(skipper)));
                return skipper;
            });
    }

    @Transactional
    public Optional<SkipperListingDto> saveDraft(Long userId, Long crewId, SkipperListingDto dto) {
        var crewOld = crewService.findByUserAndCrew(userId, crewId)
                .orElse(null);

        if (crewOld == null || !Status.DRAFT.equals(crewOld.getStatus())) {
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
                company = TransformCompanyDetails.fromDto(dto.getCompany(), crewOld.getUser());
                company = companyDetailsService.save(company);
            }
            else if (Status.ACTIVE.equals(companyFromDB.getStatus())) {
                company = TransformCompanyDetails.get(dto.getCompany().getId());
            }
        }

        var crew = TransformSkipper.copyFromDto(dto, crewOld, company);
        crew = crewService.save(crew);
        logger.info("Update crew with id: {}", crew.getId());

        return Optional.of(TransformSkipper.toListingDto(crew, mediaUrls));
    }

    public ObjectNode submitForReview(
            Long userId,
            Long crewId,
            MultipartFile frontFile,
            String frontMeta,
            MultipartFile backFile,
            String backMeta
    ) throws IOException {
        SkipperListingDto values = transaction.execute(status -> findDraft(userId, crewId)
                .map(crew -> TransformSkipper.toListingDto(crew, mediaUrls))
                .orElse(null));

        if (values == null) {
            return JsonNodeFactory.instance.objectNode()
                    .put("status", "wrong state of status");
        }

        ObjectNode errors = validateUpTo(values, SkipperStep.STEP_4);
        if (!errors.isEmpty()) return errors;

        MediaMetadata frontMediaMeta = jsonMapper.readValue(frontMeta, MediaMetadata.class);
        MediaMetadata backMediaMeta = jsonMapper.readValue(backMeta, MediaMetadata.class);
        SkippitFile frontSkippitFile = uploadFacade.upload(crewId, UploadType.IDENTITY_CARD, frontFile, frontMediaMeta);
        SkippitFile backSkippitFile = uploadFacade.upload(crewId, UploadType.IDENTITY_CARD, backFile, backMediaMeta);

        transaction.executeWithoutResult(status -> {
            Skipper crew = findDraft(userId, crewId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
            CompanyDetails company = crew.getCompany();
            if (company != null && Status.DRAFT.equals(company.getStatus())) {
                company.setStatus(Status.ACTIVE);
                companyDetailsService.save(company);
            }

            crew.setStatus(Status.PENDING);
            crew.getFiles().add(frontSkippitFile);
            crew.getFiles().add(backSkippitFile);
            crewService.save(crew);
        });

        return errors;
    }

    public List<SkipperQualificationResponse> addQualification(
            Long userId,
            Long crewId,
            MultipartFile file,
            String meta,
            Long qualification,
            String other
    ) throws IOException {
        if (findDraft(userId, crewId).isEmpty()) {
            return List.of();
        }

        MediaMetadata mediaMeta = jsonMapper.readValue(meta, MediaMetadata.class);

        SkippitFile skippitFile = uploadFacade.upload(crewId, UploadType.QUALIFICATION, file, mediaMeta);

        return transaction.execute(status -> {
            Skipper crewOld = findDraft(userId, crewId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
            crewOld.getQualifications()
                .add(
                    SkipperQualificationAssoc.builder()
                        .crew(crewOld)
                        .qualification(TransformQualification.get(qualification))
                        .other(other)
                        .photo(skippitFile)
                        .build()
                );
            crewOld = crewService.save(crewOld);

            return crewOld.getQualifications()
                    .stream()
                    .map(assoc -> SkipperQualificationResponse.from(assoc, mediaUrls))
                    .toList();
        });
    }

    @Transactional
    public void deleteQualification(Long userId, Long crewId, Long id) {
        var crew = crewService.findByUserAndCrew(userId, crewId)
                .orElse(null);

        if (crew == null || !Status.DRAFT.equals(crew.getStatus())) {
            return;
        }

        crew.setQualifications(
            crew.getQualifications()
                .stream()
                .filter(qualification -> !qualification.getId().equals(id))
                .collect(Collectors.toSet())
        );
        crewService.save(crew);
    }

    public void addCompany(Long crewId, CompanyDetails company) {
        Skipper crew = crewService.findById(crewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        crew.setStep(SkipperStep.STEP_4);
        crew.setCompany(company);
        crewService.save(crew);
    }

    public void changeStatus(Long userId, Long crewId, Status status) {
        Skipper crew = crewService.findByUserAndCrew(userId, crewId)
                .filter(found -> found.anyStatus(Status.ACTIVE, Status.HIDDEN))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        crew.setStatus(status);
        crewService.save(crew);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long userId, Long crewId) {
        var availability = Optional.ofNullable(findOwnedCrew(userId, crewId).getAvailability())
                .orElseGet(Availability::new);
        return AvailabilityResponse.from(availability, ActiveTimezones.EUROPE_ATHENS);
    }

    public Availability saveAvailabilityOptions(Long userId, Long crewId, AvailabilityDto dto) {
        Skipper crew = findOwnedCrew(userId, crewId);
        Availability availability = Optional.ofNullable(crew.getAvailability())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(crew)));
        TransformAvailability.copyOptionsFromDto(availability, dto);
        return availabilityService.save(availability);
    }

    public List<AvailabilityDate> replaceAvailabilityDates(Long userId, Long crewId, LocalDate startDate, LocalDate endDate, Integer amount, Integer discount) {
        return availabilityService.replaceDates(findOwnedCrew(userId, crewId), startDate, endDate, amount, discount);
    }

    public void deleteFutureAvailabilityDates(Long userId, Long crewId) {
        availabilityService.deleteFutureDatesByProduct(findOwnedCrew(userId, crewId).getId(), ActiveTimezones.EUROPE_ATHENS);
    }

    private Optional<Skipper> findDraft(Long userId, Long crewId) {
        return crewService.findByUserAndCrew(userId, crewId)
                .filter(crew -> Status.DRAFT.equals(crew.getStatus()));
    }

    private Skipper findOwnedCrew(Long userId, Long crewId) {
        return crewService.findByUserAndCrew(userId, crewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public boolean delete(Long skipperId, Long userId) {
        return crewService.deleteCrew(skipperId, userId) > 0;
    }

    public boolean editBio(Long crewId, Long userId, String bio) {
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setBio(bio.trim());
                    return crewService.save(skipper);
                })
                .isPresent();
    }

    public boolean editLanguages(Long crewId, Long userId, List<Language> languages) {
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setLanguages(new HashSet<>(languages));
                    return crewService.save(skipper);
                })
                .isPresent();
    }

    public boolean editRegions(Long crewId, Long userId, List<RegionDto> regions) {
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setRegions(
                        regions
                            .stream()
                            .map(TransformLocation::fromDto)
                            .collect(Collectors.toSet())
                    );
                    return crewService.save(skipper);
                })
                .isPresent();
    }

    public boolean editTags(Long crewId, Long userId, List<TagDto> tags) {
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setTags(
                        tags
                            .stream()
                            .map(TransformTag::fromDto)
                            .collect(Collectors.toSet())
                    );
                    return crewService.save(skipper);
                })
                .isPresent();
    }

    public boolean editPhone(Long crewId, Long userId, PhoneDto phone) {
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setPhone(TransformPhone.fromDto(phone));
                    return crewService.save(skipper);
                })
                .isPresent();
    }

    public boolean editBirth(Long crewId, Long userId, LocalDate birth) {
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setBirthday(birth);
                    return crewService.save(skipper);
                })
                .isPresent();
    }
}
