package com.skippit.booking;

import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.location.GeographyService;
import com.skippit.location.PlaceResponse;
import com.skippit.location.PlaceTree;
import com.skippit.review.ReviewRepository;
import com.skippit.storage.MediaUrls;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

@Component
public class BookingViews {
    private final GeographyService geographyService;
    private final ReviewRepository reviewRepository;
    private final MediaUrls mediaUrls;

    public BookingViews(GeographyService geographyService, ReviewRepository reviewRepository, MediaUrls mediaUrls) {
        this.geographyService = geographyService;
        this.reviewRepository = reviewRepository;
        this.mediaUrls = mediaUrls;
    }

    public Page<BookingResponse> summaries(Page<Booking> bookings, Long viewerId, Locale locale) {
        View view = view(bookings.getContent(), locale);
        return bookings.map(booking -> BookingResponse.from(booking, view.departure(booking), view.actions(booking, viewerId), mediaUrls));
    }

    public BookingResponse summary(Booking booking, Long viewerId, Locale locale) {
        View view = view(List.of(booking), locale);
        return BookingResponse.from(booking, view.departure(booking), view.actions(booking, viewerId), mediaUrls);
    }

    public Function<Booking, ConversationBookingResponse> forConversations(List<Booking> bookings, Long viewerId, Locale locale) {
        View view = view(bookings.stream().filter(Objects::nonNull).toList(), locale);
        return booking -> booking == null ? null : ConversationBookingResponse.from(booking, view.departure(booking), view.actions(booking, viewerId), mediaUrls);
    }

    public BookingDetailsResponse details(Booking booking, Long viewerId, Locale locale) {
        View view = view(List.of(booking), locale);
        return BookingDetailsResponse.from(booking, view.departure(booking), view.actions(booking, viewerId), booking.getUser().getId().equals(viewerId),
                reviewRepository.findByBookingId(booking.getId()).orElse(null), mediaUrls);
    }

    private View view(List<Booking> bookings, Locale locale) {
        Set<Long> reviewed = bookings.isEmpty() ? Set.of() : reviewRepository.findReviewedBookingIds(bookings.stream().map(Booking::getId).toList());
        return new View(geographyService.tree(), reviewed, DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS), locale);
    }

    private record View(PlaceTree tree, Set<Long> reviewed, LocalDate today, Locale locale) {
        PlaceResponse departure(Booking booking) {
            return booking.getDeparture() == null ? null : tree.response(booking.getDeparture().getId(), locale);
        }

        List<BookingAction> actions(Booking booking, Long viewerId) {
            return booking.actionsFor(viewerId, today, reviewed.contains(booking.getId()));
        }
    }
}
