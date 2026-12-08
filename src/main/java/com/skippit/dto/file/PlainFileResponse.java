package com.skippit.dto.file;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PlainFileResponse(Long id, String filename, String alt, UploadType uploadType) implements FileResponse {
    public static PlainFileResponse from(SkippitFile file) {
        return new PlainFileResponse(file.getId(), file.getFilename(), file.getAlt(), file.getUploadType());
    }
}
