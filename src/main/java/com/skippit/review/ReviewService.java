package com.skippit.review;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingRepository;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.ListUtils;
import com.skippit.skipper.Skipper;
import com.skippit.skipper.SkipperRepository;
import com.skippit.skipper.SkipperReviewAssoc;
import com.skippit.skipper.SkipperReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewService extends AbstractService<Review, ReviewRepository> {
    private final BookingRepository bookingRepository;
    private final SkipperRepository skipperRepository;
    private final SkipperReviewRepository skipperReviewRepository;

    public ReviewService(
            ReviewRepository repo,
            BookingRepository bookingRepository,
            SkipperRepository skipperRepository,
            SkipperReviewRepository skipperReviewRepository
    ) {
        super(repo);
        this.bookingRepository = bookingRepository;
        this.skipperRepository = skipperRepository;
        this.skipperReviewRepository = skipperReviewRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsBySkipper(Long id) {
        List<SkipperReviewAssoc> skipperReviewAssocs = skipperReviewRepository.findAllBySkipperIdAndReviewBookingIsNotNullOrderByReviewInsertedAtDesc(id);
        if ( ListUtils.isEmpty(skipperReviewAssocs) ) {
            return new ArrayList<>();
        }
        return skipperReviewAssocs
                .stream()
                .map(SkipperReviewAssoc::getReview)
                .map(ReviewResponse::from)
                .toList();
    }

    public Long createReview(Long userId, ReviewDto dto) {
        Skipper skipper = skipperRepository.findById(dto.getCrew().id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // the lock comes before the check for an earlier review, so a parallel request for this trip waits and then sees that review
        Booking trip = bookingRepository.findForUpdateByIdAndUserId(dto.getBooking().id(), userId)
                .filter(booking -> booking.getProduct().getId().equals(skipper.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!trip.isCompletedSkipperTrip(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS)) || repo.existsByBookingId(trip.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        Review review = new Review(dto);
        review.setUser(trip.getUser());
        review.setBooking(trip);
        review = save(review);
        skipperReviewRepository.save(new SkipperReviewAssoc(new SkipperReviewAssoc.ID(skipper.getId(), review.getId()), skipper, review));
        return review.getId();
    }
}
