package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.booking.BookingDto;
import com.tnt.skipper.model.book.BookStatus;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.repository.book.BookingRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.specifications.BookingsSpecs;
import com.tnt.skipper.transform.booking.TransformBooking;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.utils.DateUtils;
import com.tnt.skipper.utils.RepositoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Service
public class BookingService extends AbstractService<Booking, BookingRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookingService";

	/**
	 * Constructor
	 *
	 * @param repo BookingRepository
	 */
	@Autowired
	public BookingService(BookingRepository repo) {
		super(repo);
	}

    /**
     * Find all orders for a user
     *
     * @param userId Long
     * @return List<Booking>
     */
    public Page<Booking> findForUser(Long userId, Pageable pageable) {
        return getRepo().findAllByUserId(userId, pageable);
    }

	/**
	 * Find all orders for a crew
	 * @param userId Long
	 * @return List<Booking>
	 */
	public Page<BookingDto> findForUser(Long userId, PageFilters pageFilters, String quickFilter, @Nullable String[] sort, String timezone) {
        LocalDate now = DateUtils.nowZoned(timezone);
        Specification<Booking> specs = Specification.where(BookingsSpecs.forCrewUser(userId));
        if ("pending".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.pendingApproval(now));
        }
        else if ("current".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.current(now));
        }
        else if ("upcoming".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.upcoming(now));
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return getRepo()
                .findAll(specs, pageable)
                .map(TransformBooking::toDto);
	}

    /**
     * Retrieves an Optional<Order> for the given orderId and crewUserId.
     *
     * @param orderId    The ID of the order to retrieve
     * @param crewUserId The ID of the crew user
     * @return Optional<Booking>
     */
    public Optional<Booking> findByIdAndCrewUser(Long orderId, Long crewUserId) {
        return getRepo().findByIdAndCrewUser(orderId, TransformUser.get(crewUserId));
    }

    /**
     * Find an order by id for a user
     *
     * @param id Long
     * @param userId Long
     * @return Optional<Booking>
     */
    public Optional<Booking> findByIdForUser(Long id, Long userId) {
        return getRepo().findOneByIdAndUserId(id, userId);
    }

    /**
     * Updates the status of a booking.
     *
     * @param userId    The ID of the user who requested the update
     * @param bookingId The ID of the booking to update
     * @param status    The updated status of the booking
     * @return The number of bookings updated (should be 1 or 0)
     */
    public int updateBookingStatus(Long userId, Long bookingId, BookStatus status) {
        return getRepo().updateBookingStatus(TransformUser.get(userId), bookingId, status);
    }
}
