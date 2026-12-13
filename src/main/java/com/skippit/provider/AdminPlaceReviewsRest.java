package com.skippit.provider;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/place-reviews")
public class AdminPlaceReviewsRest {
    private final PlaceReviewService reviewService;

    public AdminPlaceReviewsRest(PlaceReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<AdminPlaceReviewResponse> get() {
        return reviewService.findAll();
    }

    @PutMapping("/{reviewId}")
    public AdminPlaceReviewResponse put(@CurrentUser AuthUser actor, @PathVariable Long reviewId, @RequestBody @Valid PlaceReviewDecision decision) {
        return reviewService.decide(actor, reviewId, decision);
    }
}
