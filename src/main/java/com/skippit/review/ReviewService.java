package com.skippit.review;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingRepository;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.product.ProductType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReviewService extends AbstractService<Review, ReviewRepository> {
    private final BookingRepository bookingRepository;

    public ReviewService(ReviewRepository repo, BookingRepository bookingRepository) {
        super(repo);
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsBySkipper(Long id) {
        return repo.findAllByBookingProductIdOrderByInsertedAtDesc(id)
                .stream()
                .map(ReviewResponse::from)
                .toList();
    }

    public Long createReview(Long userId, ReviewDto dto) {
        // the lock comes before the check for an earlier review, so a parallel request for this trip waits and then sees that review
        Booking trip = bookingRepository.findForUpdateByIdAndUserId(dto.getBooking().id(), userId)
                .filter(booking -> booking.getProductType() == ProductType.SKIPPER)
                .filter(booking -> booking.getProduct().getId().equals(dto.getCrew().id()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!trip.isCompletedSkipperTrip(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS)) || repo.existsByBookingId(trip.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        Review review = new Review(dto);
        review.setUser(trip.getUser());
        review.setBooking(trip);
        return save(review).getId();
    }
}
