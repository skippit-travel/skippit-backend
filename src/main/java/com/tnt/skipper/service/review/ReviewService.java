package com.tnt.skipper.service.review;

import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.review.Review;
import com.tnt.skipper.model.review.ReviewAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.BusinessAccountRepository;
import com.tnt.skipper.repository.review.ReviewAssocRepository;
import com.tnt.skipper.repository.review.ReviewRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(ReviewService.SPRING_KEY)
public class ReviewService extends AbstractService<Review, ReviewRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.review.ReviewService";

	private ReviewAssocRepository reviewAssocRepository;
	private BusinessAccountRepository businessAccountRepository;

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	public ReviewService(ReviewRepository repo, ReviewAssocRepository reviewAssocRepository, BusinessAccountRepository businessAccountRepository) {
		super(repo);
		this.reviewAssocRepository = reviewAssocRepository;
		this.businessAccountRepository = businessAccountRepository;
	}

	/**
	 * Get all reviews for account
	 *
	 * @param id
	 * @return
	 */
	public List<Review> getReviewsByAccount(Long id) {
		List<ReviewAssoc> reviewAssocs = reviewAssocRepository.findAllByAccountId(id);
		if ( ListUtils.isEmpty(reviewAssocs) ) {
			return new ArrayList<>();
		}
		return reviewAssocs
				.stream()
				.map(ReviewAssoc::getReview)
				.collect(Collectors.toList());
	}

	/**
	 * Create new Review from user
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	public Long createReview(User user, ReviewDto dto) {
		Optional<BusinessAccount> account = businessAccountRepository.findById(dto.getAccount().getId());

		if ( account.isPresent() ) {
			// Create and save new Review
			Review review = new Review(dto);
			review.setUser(user);
			review = save(review);

			// Create and save association with account for new Review
			ReviewAssoc assoc = new ReviewAssoc();
			assoc.setAccount(account.get());
			assoc.setReview(review);
			reviewAssocRepository.save(assoc);

			return review.getId();
		}

		return null;
	}
}
