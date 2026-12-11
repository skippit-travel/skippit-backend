package com.skippit.storage;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record DocResponse(@NotNull Long id, @NotNull String filename, String alt, @NotNull UploadType uploadType, @NotNull String url) implements FileResponse {
    public static DocResponse from(SkippitFile file, MediaUrls mediaUrls) {
        return new DocResponse(
                file.getId(),
                file.getFilename(),
                file.getAlt(),
                file.getUploadType(),
                mediaUrls.url(MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL))
        );
    }
}
