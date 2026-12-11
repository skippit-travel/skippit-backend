package com.skippit.storage;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PlainFileResponse(@NotNull Long id, @NotNull String filename, String alt, @NotNull UploadType uploadType) implements FileResponse {
    public static PlainFileResponse from(SkippitFile file) {
        return new PlainFileResponse(file.getId(), file.getFilename(), file.getAlt(), file.getUploadType());
    }
}
