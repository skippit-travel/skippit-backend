package com.skippit.service.review;

import com.skippit.dto.review.ReviewDto;
import com.skippit.dto.review.ReviewResponse;
import com.skippit.model.product.skipper.assoc.SkipperReviewAssoc;
import com.skippit.model.review.Review;
import com.skippit.model.user.User;
import com.skippit.repository.product.skipper.SkipperRepository;
import com.skippit.repository.product.skipper.assoc.SkipperReviewRepository;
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
    private final SkipperRepository crewRepository;
    private final SkipperReviewRepository crewReviewRepository;

    public ReviewService(ReviewRepository repo, SkipperRepository crewRepository, SkipperReviewRepository crewReviewRepository) {
        super(repo);
        this.crewRepository = crewRepository;
        this.crewReviewRepository = crewReviewRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByCrew(Long id) {
        List<SkipperReviewAssoc> crewReviewAssocs = crewReviewRepository.findAllByCrewId(id);
        if ( ListUtils.isEmpty(crewReviewAssocs) ) {
            return new ArrayList<>();
        }
        return crewReviewAssocs
                .stream()
                .map(SkipperReviewAssoc::getReview)
                .map(ReviewResponse::from)
                .toList();
    }

    public Optional<Long> createReview(User user, ReviewDto dto) {
        return crewRepository.findById(dto.getCrew().id())
                .map(crew -> {
                    Review review = new Review(dto);
                    review.setUser(user);
                    review = save(review);

                    crewReviewRepository.save(new SkipperReviewAssoc(new SkipperReviewAssoc.ID(crew.getId(), review.getId()), crew, review));

                    return review.getId();
                });
    }
}
