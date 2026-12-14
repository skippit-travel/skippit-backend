package com.skippit.yacht;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/admin/yacht-reviews")
public class AdminYachtReviewsRest {
    private final OwnershipReviewService reviewService;

    public AdminYachtReviewsRest(OwnershipReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<AdminReviewTeaserResponse> list(@RequestParam(defaultValue = "false") boolean decided) {
        return reviewService.queue(decided);
    }

    @GetMapping("/{reviewId}")
    public AdminReviewResponse get(@PathVariable Long reviewId, @RequestParam(defaultValue = "en") Locale locale) {
        return reviewService.detail(reviewId, locale);
    }

    @GetMapping("/{reviewId}/proofs/{fileId}")
    public ResponseEntity<byte[]> proof(@PathVariable Long reviewId, @PathVariable Long fileId) {
        return ProofDownload.of(reviewService.adminProof(reviewId, fileId));
    }

    @PostMapping("/{reviewId}/approve")
    public AdminReviewResponse approve(@CurrentUser AuthUser user, @PathVariable Long reviewId, @RequestBody @Valid ReviewApproveDto dto,
                                       @RequestParam(defaultValue = "en") Locale locale) {
        return reviewService.approve(reviewId, dto, user.getId(), locale);
    }

    @PostMapping("/{reviewId}/reject")
    public AdminReviewResponse reject(@CurrentUser AuthUser user, @PathVariable Long reviewId, @RequestBody @Valid ReviewRejectDto dto,
                                      @RequestParam(defaultValue = "en") Locale locale) {
        return reviewService.reject(reviewId, dto, user.getId(), locale);
    }
}
