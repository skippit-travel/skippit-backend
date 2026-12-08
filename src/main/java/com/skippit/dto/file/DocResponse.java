package com.skippit.dto.file;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.file.storage.MediaKeys;
import com.skippit.service.file.storage.MediaUrls;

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
