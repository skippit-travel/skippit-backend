package com.tnt.skipper.service.review;

import com.tnt.skipper.dto.review.ReviewDto;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.assoc.CrewReviewAssoc;
import com.tnt.skipper.model.review.Review;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.product.crew.CrewRepository;
import com.tnt.skipper.repository.product.crew.assoc.CrewReviewRepository;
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

	private final CrewRepository crewRepository;
	private final CrewReviewRepository crewReviewRepository;

	/**
	 * Constructor
	 *
	 * @param repo ReviewRepository
	 * @param crewRepository CrewRepository
	 * @param crewReviewRepository CrewReviewRepository
	 */
	public ReviewService(ReviewRepository repo, CrewRepository crewRepository, CrewReviewRepository crewReviewRepository) {
		super(repo);
		this.crewRepository = crewRepository;
		this.crewReviewRepository = crewReviewRepository;
	}

	/**
	 * Get all reviews for crew
	 *
	 * @param id Id of crew to find reviews for
	 * @return The found reviews
	 */
	public List<Review> getReviewsByCrew(Long id) {
		List<CrewReviewAssoc> crewReviewAssocs = crewReviewRepository.findAllByCrewId(id);
		if ( ListUtils.isEmpty(crewReviewAssocs) ) {
			return new ArrayList<>();
		}
		return crewReviewAssocs
				.stream()
				.map(CrewReviewAssoc::getReview)
				.toList();
	}

	/**
	 * Create new Review from user
	 *
	 * @param user User who creates the review
	 * @param dto The review data
	 * @return The id of created review
	 */
	public Long createReview(User user, ReviewDto dto) {
		Optional<Crew> crew = crewRepository.findById(dto.getCrew().getId());

		if ( crew.isPresent() ) {
			// Create and save new Review
			Review review = new Review(dto);
			review.setUser(user);
			review = save(review);

			// Create and save association with crew for new Review
			CrewReviewAssoc assoc = new CrewReviewAssoc();
			assoc.setCrew(crew.get());
			assoc.setReview(review);
			crewReviewRepository.save(assoc);

			return review.getId();
		}

		return null;
	}
}
