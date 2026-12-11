package com.skippit.review;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(value = "/api/reviews")
public class ReviewRest {
    private final Logger logger = LoggerFactory.getLogger(ReviewRest.class);

    private final ReviewService reviewService;

    public ReviewRest(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<ReviewResponse> get(@RequestParam("crew") Long skipperId) {
        return reviewService.getReviewsBySkipper(skipperId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Long post(@CurrentUser AuthUser authUser, @RequestBody @Validated ReviewDto dto) {
        if ( dto.getCrew() == null || dto.getCrew().id() == null ) {
            logger.info("Skipper id not provided");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        return reviewService.createReview(authUser.getId(), dto);
    }
}
