package com.skippit.rest.review;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.review.ReviewDto;
import com.skippit.model.review.Review;
import com.skippit.model.user.User;
import com.skippit.service.message.ErrorService;
import com.skippit.service.review.ReviewService;
import com.skippit.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/reviews")
public class ReviewRest {
    private final Logger logger = LoggerFactory.getLogger(ReviewRest.class);

    private final ReviewService reviewService;
    private final ErrorService errorMsgService;

    public ReviewRest(ReviewService reviewService, ErrorService errorMsgService) {
        this.reviewService = reviewService;
        this.errorMsgService = errorMsgService;
    }

    @GetMapping
    public ResponseEntity<Object> get(@RequestParam("crew") Long crew) {
        List<Review> reviews = reviewService.getReviewsByCrew(crew);
        List<ReviewDto> reviewDtos = reviews.stream()
                .map(Review::toDto)
                .toList();
        return ResponseEntity.ok(reviewDtos);
    }

    @PostMapping
    public ResponseEntity<Object> post(@CurrentUser AuthUser authUser, @RequestBody ReviewDto dto) {
        if ( dto.getCrew() == null || dto.getCrew().getId() == null ) {
            logger.info("Crew id not provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMsgService.getError("error.crew.id.not-provided"));
        }

        User user = TransformUser.authToUser(authUser);
        Long reviewId = reviewService.createReview(user, dto);
        if ( reviewId == null ) {
            logger.info("Could not find crew with id: {}", dto.getCrew().getId());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorMsgService.getError("error.not-found"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewId);
    }
}
