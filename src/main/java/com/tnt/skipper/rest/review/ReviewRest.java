package com.tnt.skipper.rest.review;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.review.Review;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.service.review.ReviewService;
import com.tnt.skipper.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/reviews")
public class ReviewRest {
	private final Logger logger = LoggerFactory.getLogger(ReviewRest.class);

	private final ReviewService reviewService;
	private final ErrorMessageService errorMsgService;

	/**
	 * Constructor
	 *
	 * @param reviewService ReviewService
	 * @param errorMsgService ErrorMessageService
	 */
	@Autowired
	public ReviewRest(ReviewService reviewService, ErrorMessageService errorMsgService) {
		this.reviewService = reviewService;
		this.errorMsgService = errorMsgService;
	}

	/**
	 * Get reviews for account
	 * @param account Account id
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@RequestParam("account") Long account) {
		List<Review> reviews = reviewService.getReviewsByAccount(account);
		List<ReviewDto> reviewDtos = reviews.stream()
				.map(Review::toDto)
				.collect(Collectors.toList());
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
		if ( dto.getAccount() == null || dto.getAccount().getId() == null ) {
			logger.info("Account id not provided");
			ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMsgService.getError("error.account.id.not-provided"));
		}

		// Create the Review
		User user = TransformUser.authToUser(authUser);
		Long reviewId = reviewService.createReview(user, dto);
		if ( reviewId == null ) {
			logger.info("Could not find account with id: {}", dto.getAccount().getId());
			ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorMsgService.getError("error.not-found"));
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(reviewId);
	}
}
