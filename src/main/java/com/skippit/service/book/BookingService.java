package com.skippit.service.book;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.booking.BookingDto;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.security.model.AuthUser;
import com.skippit.repository.book.BookingRepository;
import com.skippit.service.AbstractService;
import com.skippit.specifications.BookingsSpecs;
import com.skippit.transform.booking.TransformBooking;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.RepositoryUtils;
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
    private final MediaUrls mediaUrls;

	public static final String SPRING_KEY = "com.skippit.service.book.BookingService";

	/**
	 * Constructor
	 *
	 * @param repo BookingRepository
	 */
	@Autowired
	public BookingService(BookingRepository repo, MediaUrls mediaUrls) {
		super(repo);
        this.mediaUrls = mediaUrls;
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
     * Finds bookings for a specific user based on filters and sorting options.
     *
     * @param userId        The ID of the user to find bookings for
     * @param pageFilters   The filters to apply for pagination (page number, page size)
     * @param quickFilter   The quick filter to apply for bookings (options: "pending", "current", "upcoming")
     * @param sort          The sorting options for the bookings (format: "field:direction")
     * @return List<Booking>
     */
	public Page<BookingDto> findForUser(Long userId, PageFilters pageFilters, String quickFilter, @Nullable String[] sort) {
        LocalDate now = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        Specification<Booking> specs = Specification.where(BookingsSpecs.forProductUser(userId));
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
                .map(mediaItem -> TransformBooking.toDto(mediaItem, mediaUrls));
	}

    /**
     * Retrieves an Optional<Order> for the given orderId and crewUserId.
     *
     * @param orderId    The ID of the order to retrieve
     * @param productUserId The ID of the crew user
     * @return Optional<Booking>
     */
    public Optional<Booking> findByIdAndProductUser(Long orderId, Long productUserId) {
        return getRepo().findByIdAndProductUserId(orderId, productUserId);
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

    public Optional<Booking> changeStatus(Long bookingId, AuthUser actor, BookStatus status) {
        Optional<Booking> booking = actor.isAdmin()
                ? getRepo().findById(bookingId)
                : getRepo().findByIdAndProductUserId(bookingId, actor.getId());
        booking.ifPresent(found -> found.setBookStatus(status));
        return booking;
    }
}
