package com.tnt.skipper.service.review;

import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.review.AccountReviewAssoc;
import com.tnt.skipper.model.review.Review;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.AccountRepository;
import com.tnt.skipper.repository.review.AccountReviewRepository;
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

	private final AccountRepository accountRepository;
	private final AccountReviewRepository accountReviewRepository;

	/**
	 * Constructor
	 *
	 * @param repo ReviewRepository
	 * @param accountRepository AccountRepository
	 * @param accountReviewRepository AccountReviewRepository
	 */
	public ReviewService(ReviewRepository repo, AccountRepository accountRepository, AccountReviewRepository accountReviewRepository) {
		super(repo);
		this.accountRepository = accountRepository;
		this.accountReviewRepository = accountReviewRepository;
	}

	/**
	 * Get all reviews for account
	 *
	 * @param id Id of account to find reviews for
	 * @return The found reviews
	 */
	public List<Review> getReviewsByAccount(Long id) {
		List<AccountReviewAssoc> accountReviewAssocs = accountReviewRepository.findAllByAccountId(id);
		if ( ListUtils.isEmpty(accountReviewAssocs) ) {
			return new ArrayList<>();
		}
		return accountReviewAssocs
				.stream()
				.map(AccountReviewAssoc::getReview)
				.collect(Collectors.toList());
	}

	/**
	 * Create new Review from user
	 *
	 * @param user User who creates the review
	 * @param dto The review data
	 * @return The id of created review
	 */
	public Long createReview(User user, ReviewDto dto) {
		Optional<Account> account = accountRepository.findById(dto.getAccount().getId());

		if ( account.isPresent() ) {
			// Create and save new Review
			Review review = new Review(dto);
			review.setUser(user);
			review = save(review);

			// Create and save association with account for new Review
			AccountReviewAssoc assoc = new AccountReviewAssoc();
			assoc.setAccount(account.get());
			assoc.setReview(review);
			accountReviewRepository.save(assoc);

			return review.getId();
		}

		return null;
	}
}
