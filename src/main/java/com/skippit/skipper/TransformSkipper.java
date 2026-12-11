package com.skippit.skipper;

import com.skippit.common.EntityRef;
import com.skippit.common.ListUtils;
import com.skippit.common.Status;
import com.skippit.common.TransformPhone;
import com.skippit.company.CompanyDetails;
import com.skippit.company.TransformCompanyDetails;
import com.skippit.listing.SkipperDraftDto;
import com.skippit.listing.SkipperListingDto;
import com.skippit.location.RegionDto;
import com.skippit.location.TransformAreaGroup;
import com.skippit.location.TransformLocation;
import com.skippit.reference.TransformLanguage;
import com.skippit.reference.TransformTag;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.TransformFile;
import com.skippit.storage.UploadType;
import com.skippit.user.User;

import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

public class TransformSkipper {
    private TransformSkipper() {}

    public static Skipper getNew(User user) {
        var skipper = new Skipper();
        skipper.setStatus(Status.DRAFT);
        skipper.setStep(SkipperStep.STEP_0);
        skipper.setUser(user);
        return skipper;
    }

    public static SkipperListingDto toListingDto(Skipper ent, MediaUrls mediaUrls) {
        if ( ent == null ) return null;
        var dto = new SkipperListingDto();
        dto.setId(ent.getId());
        dto.setStatus(ent.getStatus());
        dto.setStep(ent.getStep());
        dto.setRejectionReason(ent.getRejectionReason());
        dto.setFirstName(ent.getUser().getUserDetails().getFirstName());
        dto.setLastName(ent.getUser().getUserDetails().getLastName());
        if (ent.getUser() != null) {
            dto.setName(ent.getUser().getName());
            dto.setEmail(ent.getUser().getCredentials().getEmail());
        }
        dto.setBio(ent.getBio());
        dto.setPhone(TransformPhone.toDto(ent.getPhone()));
        dto.setBirthday(ent.getBirthday());
        dto.setTypes(new ArrayList<>(ent.getTypes()));
        dto.setLicenceTypes(new ArrayList<>(ent.getLicenceTypes()));
        dto.setUserPhoto(
            ent.getUser()
                .getUserDetails()
                .getPhotos()
                .stream()
                .findFirst()
                .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                .orElse(null)
        );
        if ( !ListUtils.isEmpty(ent.getQualifications()) ) {
            dto.setQualifications(
                ent.getQualifications()
                    .stream()
                    .map(mediaItem -> TransformSkipperQualification.toDto(mediaItem, mediaUrls))
                    .sorted(Comparator.comparing(SkipperQualificationDto::getId))
                    .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getLanguages()) ) {
            dto.setLanguages(new ArrayList<>(ent.getLanguages()));
        }
        if ( !ListUtils.isEmpty(ent.getRegions()) ) {
            dto.setRegions(
                ent.getRegions()
                    .stream()
                    .<RegionDto>map(region -> RegionDto.builder()
                        .id(region.getId())
                        .code(region.getCode())
                        .name(region.getName() != null ? region.getName().get(Locale.ENGLISH) : null)
                        .build()
                    )
                    .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getAreaGroups()) ) {
            dto.setAreaGroups(ent.getAreaGroups()
                    .stream()
                    .map(TransformAreaGroup::toDtoPublic)
                    .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getFiles()) ) {
            dto.setCv(ent.getFiles()
                    .stream()
                    .filter(file -> UploadType.CV.equals(file.getUploadType()))
                    .findFirst()
                    .map(mediaItem -> TransformFile.toDto(mediaItem, mediaUrls))
                    .orElse(null)
            );
            dto.setGalleryPhotos(ent.getFiles()
                    .stream()
                    .filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
                    .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                    .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getTags()) ) {
            dto.setTags(
                ent.getTags()
                    .stream()
                    .map(TransformTag::toDto)
                    .toList()
            );
        }
        if ( ent.getCompany() != null ) {
            dto.setCompany(TransformCompanyDetails.toDto(ent.getCompany(), mediaUrls));
        }
        if ( ent.getAvailability() != null ) {
            dto.setRequireApproval(ent.getAvailability().getRequireApproval());
        }
        return dto;
    }

    public static SkipperListingDto toAdminListingDto(Skipper ent, MediaUrls mediaUrls) {
        SkipperListingDto dto = TransformSkipper.toListingDto(ent, mediaUrls);
        if (!ListUtils.isEmpty(ent.getFiles())) {
            dto.setIdPhotos(ent.getFiles()
                    .stream()
                    .filter(file -> UploadType.IDENTITY_CARD.equals(file.getUploadType()))
                    .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                    .toList()
            );
        }
        return dto;
    }

    public static Skipper copyFromDto(SkipperDraftDto dto, Skipper ent, CompanyDetails company) {
        var skipper = ent.copy();
        // Only allow step change if the new step is after to the current one
        if (dto.step() != null && dto.step().getOrder() > ent.getStep().getOrder()) skipper.setStep(dto.step());
        if (StringUtils.hasText(dto.bio())) skipper.setBio(dto.bio());
        if (dto.birthday() != null) skipper.setBirthday(dto.birthday());
        if (dto.phone() != null) skipper.setPhone(TransformPhone.update(dto.phone(), ent.getPhone()));
        if (!ListUtils.isEmpty(dto.licenceTypes())) skipper.setLicenceTypes(new HashSet<>(dto.licenceTypes()));
        if (!ListUtils.isEmpty(dto.types())) skipper.setTypes(new HashSet<>(dto.types()));
        if (!ListUtils.isEmpty(dto.languages())) {
            skipper.setLanguages(
                dto.languages()
                    .stream()
                    .map(EntityRef::id)
                    .map(TransformLanguage::get)
                    .collect(Collectors.toSet())
            );
        }

        // Only deletes here: SkippersListingRest.addQualification adds qualifications
        if ( !ListUtils.isEmpty(dto.qualifications()) ) {
            List<Long> qualificationIds = dto.qualifications()
                .stream()
                .map(EntityRef::id)
                .toList();

            skipper.setQualifications(
                skipper.getQualifications()
                    .stream()
                    .filter(assoc -> qualificationIds.contains(assoc.getId()))
                    .collect(Collectors.toSet())
            );
        }
        else {
            skipper.setQualifications(Collections.emptySet());
        }

        if ( !ListUtils.isEmpty(dto.regions()) ) {
            skipper.setRegions(
                dto.regions()
                    .stream()
                    .map(EntityRef::id)
                    .map(TransformLocation::getRegion)
                    .collect(Collectors.toSet())
            );
        }

        if ( !ListUtils.isEmpty(dto.areaGroups()) ) {
            skipper.setAreaGroups(
                dto.areaGroups()
                    .stream()
                    .map(EntityRef::id)
                    .map(TransformAreaGroup::get)
                    .collect(Collectors.toSet())
            );
        }

        if ( !ListUtils.isEmpty(dto.tags()) ) {
            skipper.setTags(
                dto.tags()
                    .stream()
                    .map(EntityRef::id)
                    .map(TransformTag::get)
                    .collect(Collectors.toSet())
            );
        }

        skipper.setCompany(company);

        return skipper;
    }
}
