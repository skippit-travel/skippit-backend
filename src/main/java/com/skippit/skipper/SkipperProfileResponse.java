package com.skippit.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.location.AreaGroupResponse;
import com.skippit.location.RegionResponse;
import com.skippit.product.ProductType;
import com.skippit.reference.Language;
import com.skippit.reference.LicenceType;
import com.skippit.reference.TagResponse;
import com.skippit.storage.FileResponse;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.UploadType;
import com.skippit.user.UserPhotoResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperProfileResponse(
        @NotNull Long id,
        @NotNull Status status,
        @NotNull LocalDateTime insertedAt,
        @NotNull ProductType type,
        @NotNull UserPhotoResponse user,
        @NotNull String name,
        String bio,
        List<CrewType> types,
        List<Language> languages,
        List<RegionResponse> regions,
        List<AreaGroupResponse> areaGroups,
        List<LicenceType> licenceTypes,
        List<SkipperProfileQualificationResponse> qualifications,
        List<TagResponse> tags,
        FileResponse cv,
        List<ImageResponse> galleryPhotos,
        @NotNull Integer completedTrips,
        Boolean requireApproval
) {
    public static SkipperProfileResponse from(Skipper skipper, Integer completedTrips, MediaUrls mediaUrls) {
        return new SkipperProfileResponse(
                skipper.getId(),
                skipper.getStatus(),
                skipper.getInsertedAt(),
                skipper.getDiscriminator(),
                UserPhotoResponse.from(skipper.getUser(), mediaUrls),
                skipper.getUser() != null ? skipper.getUser().getName() : null,
                skipper.getBio(),
                List.copyOf(skipper.getTypes()),
                List.copyOf(skipper.getLanguages()),
                skipper.getRegions().stream().map(region -> RegionResponse.from(region, Locale.ENGLISH)).toList(),
                skipper.getAreaGroups().stream().map(AreaGroupResponse::from).toList(),
                List.copyOf(skipper.getLicenceTypes()),
                skipper.getQualifications()
                        .stream()
                        .map(SkipperProfileQualificationResponse::from)
                        .sorted(Comparator.comparing(SkipperProfileQualificationResponse::id))
                        .toList(),
                skipper.getTags().stream().map(TagResponse::from).toList(),
                skipper.getFiles()
                        .stream()
                        .filter(file -> UploadType.CV.equals(file.getUploadType()))
                        .findFirst()
                        .map(file -> FileResponse.from(file, mediaUrls))
                        .orElse(null),
                skipper.getFiles()
                        .stream()
                        .filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
                        .map(file -> ImageResponse.from(file, mediaUrls))
                        .toList(),
                completedTrips,
                skipper.getAvailability() != null ? skipper.getAvailability().getRequireApproval() : null
        );
    }
}
