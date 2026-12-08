package com.skippit.storage;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record DocResponse(Long id, String filename, String alt, UploadType uploadType, String url) implements FileResponse {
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
