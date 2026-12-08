package com.skippit.service.review;

import com.skippit.dto.review.ReviewDto;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.assoc.CrewReviewAssoc;
import com.skippit.model.review.Review;
import com.skippit.model.user.User;
import com.skippit.repository.product.crew.CrewRepository;
import com.skippit.repository.product.crew.assoc.CrewReviewRepository;
import com.skippit.repository.review.ReviewRepository;
import com.skippit.service.AbstractService;
import com.skippit.utils.ListUtils;
import org.springframework.stereotype.Service;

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

    public Long createReview(User user, ReviewDto dto) {
        Optional<Crew> crew = crewRepository.findById(dto.getCrew().getId());

        if ( crew.isPresent() ) {
            Review review = new Review(dto);
            review.setUser(user);
            review = save(review);

            CrewReviewAssoc assoc = new CrewReviewAssoc();
            assoc.setCrew(crew.get());
            assoc.setReview(review);
            crewReviewRepository.save(assoc);

            return review.getId();
        }

        return null;
    }
}
