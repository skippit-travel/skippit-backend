package com.skippit.service.review;

import com.skippit.dto.review.ReviewDto;
import com.skippit.dto.review.ReviewResponse;
import com.skippit.model.product.crew.assoc.CrewReviewAssoc;
import com.skippit.model.review.Review;
import com.skippit.model.user.User;
import com.skippit.repository.product.crew.CrewRepository;
import com.skippit.repository.product.crew.assoc.CrewReviewRepository;
import com.skippit.repository.review.ReviewRepository;
import com.skippit.service.AbstractService;
import com.skippit.utils.ListUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService extends AbstractService<Review, ReviewRepository> {
    private final CrewRepository crewRepository;
    private final CrewReviewRepository crewReviewRepository;

    public ReviewService(ReviewRepository repo, CrewRepository crewRepository, CrewReviewRepository crewReviewRepository) {
        super(repo);
        this.crewRepository = crewRepository;
        this.crewReviewRepository = crewReviewRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByCrew(Long id) {
        List<CrewReviewAssoc> crewReviewAssocs = crewReviewRepository.findAllByCrewId(id);
        if ( ListUtils.isEmpty(crewReviewAssocs) ) {
            return new ArrayList<>();
        }
        return crewReviewAssocs
                .stream()
                .map(CrewReviewAssoc::getReview)
                .map(ReviewResponse::from)
                .toList();
    }

    public Optional<Long> createReview(User user, ReviewDto dto) {
        return crewRepository.findById(dto.getCrew().id())
                .map(crew -> {
                    Review review = new Review(dto);
                    review.setUser(user);
                    review = save(review);

                    CrewReviewAssoc assoc = new CrewReviewAssoc();
                    assoc.setCrew(crew);
                    assoc.setReview(review);
                    crewReviewRepository.save(assoc);

                    return review.getId();
                });
    }
}
