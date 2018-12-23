package com.tnt.skipper.rest.review;

import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.review.Review;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.service.review.ReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
	private Logger logger = LoggerFactory.getLogger(ReviewRest.class);

	private ReviewService reviewService;
	private ErrorMessageService errorMsgService;

	/**
	 * Constructor
	 *
	 * @param reviewService
	 */
	@Autowired
	public ReviewRest(ReviewService reviewService, ErrorMessageService errorMsgService) {
		this.reviewService = reviewService;
		this.errorMsgService = errorMsgService;
	}

	/**
	 *
	 * @param account
	 * @return
	 */
	@GetMapping
	public ResponseEntity get(@RequestParam("account") Long account) {
		List<Review> reviews = reviewService.getReviewsByAccount(account);
		return ResponseEntity.ok(reviews.stream().map(Review::toDto).collect(Collectors.toList()));
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity post(@AuthenticationPrincipal User user, @RequestBody ReviewDto dto) {
		if ( dto.getAccount() == null || dto.getAccount().getId() == null ) {
			logger.info("Account id not provided");
			ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMsgService.getError("error.account.id.not-provided"));
		}

		// Create the Review
		Long reviewId = reviewService.createReview(user, dto);
		if ( reviewId == null ) {
			logger.info("Could not find account with id: " + dto.getAccount().getId());
			ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorMsgService.getError("error.not-found"));
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(reviewId);
	}
}
