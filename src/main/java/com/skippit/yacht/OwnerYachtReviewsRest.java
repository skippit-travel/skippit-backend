package com.skippit.yacht;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "/api/business/yacht-reviews")
public class OwnerYachtReviewsRest {
    private final OwnershipReviewService reviewService;

    public OwnerYachtReviewsRest(OwnershipReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<OwnerReviewResponse> list(@CurrentUser AuthUser user) {
        return reviewService.findForOwner(user.getId());
    }

    @GetMapping("/{reviewId}")
    public OwnerReviewResponse get(@CurrentUser AuthUser user, @PathVariable Long reviewId) {
        return reviewService.findForOwner(user.getId(), reviewId);
    }

    @PostMapping("/{reviewId}/proofs")
    public OwnerReviewResponse addProof(@CurrentUser AuthUser user, @PathVariable Long reviewId, @RequestParam("file") MultipartFile file) throws IOException {
        return reviewService.addProof(user.getId(), reviewId, file);
    }

    @DeleteMapping("/{reviewId}/proofs/{fileId}")
    public OwnerReviewResponse deleteProof(@CurrentUser AuthUser user, @PathVariable Long reviewId, @PathVariable Long fileId) {
        return reviewService.deleteProof(user.getId(), reviewId, fileId);
    }

    @GetMapping("/{reviewId}/proofs/{fileId}")
    public ResponseEntity<byte[]> proof(@CurrentUser AuthUser user, @PathVariable Long reviewId, @PathVariable Long fileId) {
        return ProofDownload.of(reviewService.ownerProof(user.getId(), reviewId, fileId));
    }

    @PostMapping("/{reviewId}/submit")
    public OwnerReviewResponse submit(@CurrentUser AuthUser user, @PathVariable Long reviewId, @RequestBody(required = false) @Valid ReviewSubmitDto dto) {
        return reviewService.submit(user.getId(), reviewId, dto);
    }

    @PostMapping("/{reviewId}/withdraw")
    public OwnerReviewResponse withdraw(@CurrentUser AuthUser user, @PathVariable Long reviewId) {
        return reviewService.withdraw(user.getId(), reviewId);
    }
}
