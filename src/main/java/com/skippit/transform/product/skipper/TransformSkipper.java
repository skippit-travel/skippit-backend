package com.skippit.transform.product.skipper;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.location.RegionDto;
import com.skippit.dto.product.skipper.SkipperListingDto;
import com.skippit.dto.product.skipper.SkipperQualificationDto;
import com.skippit.model.base.Status;
import com.skippit.model.file.UploadType;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.product.skipper.SkipperStep;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.model.user.User;
import com.skippit.transform.TransformFile;
import com.skippit.transform.TransformPhone;
import com.skippit.transform.area.TransformAreaGroup;
import com.skippit.transform.general.TransformTag;
import com.skippit.transform.location.TransformLocation;
import com.skippit.transform.settings.TransformCompanyDetails;
import com.skippit.utils.ListUtils;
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

    public static Skipper copyFromDto(SkipperListingDto dto, Skipper ent, CompanyDetails company) {
        var skipper = ent.copy();
        // Only allow step change if the new step is after to the current one
        if (dto.getStep() != null && dto.getStep().getOrder() > ent.getStep().getOrder()) skipper.setStep(dto.getStep());
        if (StringUtils.hasText(dto.getBio())) skipper.setBio(dto.getBio());
        if (dto.getBirthday() != null) skipper.setBirthday(dto.getBirthday());
        if (dto.getPhone() != null) skipper.setPhone(TransformPhone.update(dto.getPhone(), ent.getPhone()));
        if (!ListUtils.isEmpty(dto.getLicenceTypes())) skipper.setLicenceTypes(new HashSet<>(dto.getLicenceTypes()));
        if (!ListUtils.isEmpty(dto.getTypes())) skipper.setTypes(new HashSet<>(dto.getTypes()));
        if (!ListUtils.isEmpty(dto.getLanguages())) skipper.setLanguages(new HashSet<>(dto.getLanguages()));

        // Only deletes here: SkippersListingRest.addQualification adds qualifications
        if ( !ListUtils.isEmpty(dto.getQualifications()) ) {
            List<Long> qualificationIds = dto.getQualifications()
                .stream()
                .map(SkipperQualificationDto::getId)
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

        if ( !ListUtils.isEmpty(dto.getRegions()) ) {
            skipper.setRegions(
                dto.getRegions()
                    .stream()
                    .map(TransformLocation::fromDto)
                    .collect(Collectors.toSet())
            );
        }

        if ( !ListUtils.isEmpty(dto.getAreaGroups()) ) {
            skipper.setAreaGroups(
                dto.getAreaGroups()
                    .stream()
                    .map(ag -> TransformAreaGroup.fromDto(ag, true))
                    .collect(Collectors.toSet())
            );
        }

        if ( !ListUtils.isEmpty(dto.getTags()) ) {
            skipper.setTags(
                dto.getTags()
                    .stream()
                    .map(TransformTag::fromDto)
                    .collect(Collectors.toSet())
            );
        }

        skipper.setCompany(company);

        return skipper;
    }
}
