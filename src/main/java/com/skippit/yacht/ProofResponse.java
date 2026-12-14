package com.skippit.yacht;

import com.skippit.storage.SkippitFile;
import jakarta.validation.constraints.NotNull;

public record ProofResponse(@NotNull Long id, @NotNull String name, @NotNull String contentType) {
    public static ProofResponse from(SkippitFile file) {
        return new ProofResponse(file.getId(), file.getOriginalFilename() == null ? "proof" : file.getOriginalFilename(), file.getOriginalContentType().getType());
    }
}
