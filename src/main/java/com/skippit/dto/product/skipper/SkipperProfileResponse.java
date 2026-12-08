package com.skippit.dto.product.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserPhotoResponse;
import com.skippit.dto.area.AreaGroupResponse;
import com.skippit.dto.file.FileResponse;
import com.skippit.dto.file.ImageResponse;
import com.skippit.dto.general.TagResponse;
import com.skippit.dto.location.RegionResponse;
import com.skippit.model.base.Status;
import com.skippit.model.file.UploadType;
import com.skippit.model.language.Language;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.product.skipper.SkipperType;
import com.skippit.model.qualification.LicenceType;
import com.skippit.service.file.storage.MediaUrls;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperProfileResponse(
        Long id,
        Status status,
        LocalDateTime insertedAt,
        ProductType type,
        UserPhotoResponse user,
        String name,
        String bio,
        List<SkipperType> types,
        List<Language> languages,
        List<RegionResponse> regions,
        List<AreaGroupResponse> areaGroups,
        List<LicenceType> licenceTypes,
        List<SkipperQualificationResponse> qualifications,
        List<TagResponse> tags,
        FileResponse cv,
        List<ImageResponse> galleryPhotos,
        Integer completedTrips,
        Boolean requireApproval
) {
    public static SkipperProfileResponse from(Skipper crew, Integer completedTrips, MediaUrls mediaUrls) {
        return new SkipperProfileResponse(
                crew.getId(),
                crew.getStatus(),
                crew.getInsertedAt(),
                crew.getDiscriminator(),
                UserPhotoResponse.from(crew.getUser(), mediaUrls),
                crew.getUser() != null ? crew.getUser().getName() : null,
                crew.getBio(),
                List.copyOf(crew.getTypes()),
                List.copyOf(crew.getLanguages()),
                crew.getRegions().stream().map(region -> RegionResponse.from(region, Locale.ENGLISH)).toList(),
                crew.getAreaGroups().stream().map(AreaGroupResponse::from).toList(),
                List.copyOf(crew.getLicenceTypes()),
                crew.getQualifications()
                        .stream()
                        .map(qualification -> SkipperQualificationResponse.from(qualification, mediaUrls))
                        .sorted(Comparator.comparing(SkipperQualificationResponse::id))
                        .toList(),
                crew.getTags().stream().map(TagResponse::from).toList(),
                crew.getFiles()
                        .stream()
                        .filter(file -> UploadType.CV.equals(file.getUploadType()))
                        .findFirst()
                        .map(file -> FileResponse.from(file, mediaUrls))
                        .orElse(null),
                crew.getFiles()
                        .stream()
                        .filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
                        .map(file -> ImageResponse.from(file, mediaUrls))
                        .toList(),
                completedTrips,
                crew.getAvailability() != null ? crew.getAvailability().getRequireApproval() : null
        );
    }
}
