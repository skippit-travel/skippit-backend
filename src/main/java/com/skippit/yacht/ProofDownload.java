package com.skippit.yacht;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;

final class ProofDownload {
    private ProofDownload() {}

    static ResponseEntity<byte[]> of(OwnershipReviewService.Proof proof) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(proof.contentType()))
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Disposition", ContentDisposition.attachment().filename(proof.name(), StandardCharsets.UTF_8).build().toString())
                .body(proof.content());
    }
}
