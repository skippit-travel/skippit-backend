package com.skippit.review;

import com.skippit.common.AbstractService;
import com.skippit.common.ListUtils;
import com.skippit.skipper.SkipperRepository;
import com.skippit.skipper.SkipperReviewAssoc;
import com.skippit.skipper.SkipperReviewRepository;
import com.skippit.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService extends AbstractService<Review, ReviewRepository> {
    private final SkipperRepository skipperRepository;
    private final SkipperReviewRepository skipperReviewRepository;

    public ReviewService(ReviewRepository repo, SkipperRepository skipperRepository, SkipperReviewRepository skipperReviewRepository) {
        super(repo);
        this.skipperRepository = skipperRepository;
        this.skipperReviewRepository = skipperReviewRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsBySkipper(Long id) {
        List<SkipperReviewAssoc> skipperReviewAssocs = skipperReviewRepository.findAllBySkipperId(id);
        if ( ListUtils.isEmpty(skipperReviewAssocs) ) {
            return new ArrayList<>();
        }
        return skipperReviewAssocs
                .stream()
                .map(SkipperReviewAssoc::getReview)
                .map(ReviewResponse::from)
                .toList();
    }

    public Optional<Long> createReview(User user, ReviewDto dto) {
        return skipperRepository.findById(dto.getCrew().id())
                .map(skipper -> {
                    Review review = new Review(dto);
                    review.setUser(user);
                    review = save(review);

                    skipperReviewRepository.save(new SkipperReviewAssoc(new SkipperReviewAssoc.ID(skipper.getId(), review.getId()), skipper, review));

                    return review.getId();
                });
    }
}
