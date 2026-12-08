package com.skippit.rest.review;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.review.ReviewDto;
import com.skippit.dto.review.ReviewResponse;
import com.skippit.model.user.User;
import com.skippit.service.review.ReviewService;
import com.skippit.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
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
    public List<ReviewResponse> get(@RequestParam("crew") Long crew) {
        return reviewService.getReviewsByCrew(crew)
                .stream()
                .map(ReviewResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Long post(@CurrentUser AuthUser authUser, @RequestBody ReviewDto dto) {
        if ( dto.getCrew() == null || dto.getCrew().id() == null ) {
            logger.info("Crew id not provided");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        User user = TransformUser.authToUser(authUser);
        return reviewService.createReview(user, dto)
                .orElseThrow(() -> {
                    logger.info("Could not find crew with id: {}", dto.getCrew().id());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });
    }
}
