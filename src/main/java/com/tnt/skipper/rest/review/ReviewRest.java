package com.tnt.skipper.rest.review;

import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.review.Review;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.message.ErrorService;
import com.tnt.skipper.service.review.ReviewService;
import com.tnt.skipper.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/reviews")
public class ReviewRest {
	private final Logger logger = LoggerFactory.getLogger(ReviewRest.class);

	private final ReviewService reviewService;
	private final ErrorService errorMsgService;

	/**
	 * Constructor
	 *
	 * @param reviewService ReviewService
	 * @param errorMsgService ErrorMessageService
	 */
	@Autowired
	public ReviewRest(ReviewService reviewService, ErrorService errorMsgService) {
		this.reviewService = reviewService;
		this.errorMsgService = errorMsgService;
	}

	/**
	 * Get reviews for crew
	 * @param crew Crew id
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@RequestParam("crew") Long crew) {
		List<Review> reviews = reviewService.getReviewsByCrew(crew);
		List<ReviewDto> reviewDtos = reviews.stream()
				.map(Review::toDto)
				.toList();
		return ResponseEntity.ok(reviewDtos);
	}

	/**
	 * Create a user review
	 *
	 * @param authUser Logged in user
	 * @param dto The review to be saved
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> post(@CurrentUser AuthUser authUser, @RequestBody ReviewDto dto) {
		if ( dto.getCrew() == null || dto.getCrew().getId() == null ) {
			logger.info("Crew id not provided");
			ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMsgService.getError("error.crew.id.not-provided"));
		}

		// Create the Review
		User user = TransformUser.authToUser(authUser);
		Long reviewId = reviewService.createReview(user, dto);
		if ( reviewId == null ) {
			logger.info("Could not find crew with id: {}", dto.getCrew().getId());
			ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorMsgService.getError("error.not-found"));
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(reviewId);
	}
}
