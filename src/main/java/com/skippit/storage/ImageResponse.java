package com.skippit.storage;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ImageResponse(
        Long id,
        String alt,
        @NotNull String original,
        @NotNull String thumbnail,
        @NotNull String small,
        @NotNull String medium,
        @NotNull String large,
        @NotNull UploadType uploadType
) implements FileResponse {
    public static ImageResponse from(SkippitFile file, MediaUrls mediaUrls) {
        if (file == null) return null;
        return new ImageResponse(
                file.getId(),
                file.getAlt(),
                url(file, SkippitFile.SIZE.ORIGINAL, mediaUrls),
                url(file, SkippitFile.SIZE.THUMBNAIL, mediaUrls),
                url(file, SkippitFile.SIZE.SMALL, mediaUrls),
                url(file, SkippitFile.SIZE.MEDIUM, mediaUrls),
                url(file, SkippitFile.SIZE.LARGE, mediaUrls),
                file.getUploadType()
        );
    }

    public static ImageResponse fromNausys(String url) {
        return new ImageResponse(null, "", url, url, url, url, url, UploadType.GALLERY);
    }

    public static ImageResponse empty() {
        return new ImageResponse(null, null, null, null, null, null, null, null);
    }

    private static String url(SkippitFile file, SkippitFile.SIZE size, MediaUrls mediaUrls) {
        return mediaUrls.url(MediaKeys.key(file.getFilename(), file.getContentType(), size));
    }
}
