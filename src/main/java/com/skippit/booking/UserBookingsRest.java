package com.skippit.booking;

import com.skippit.common.PageFilters;
import com.skippit.common.RepositoryUtils;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping(value = "/api/user/bookings")
public class UserBookingsRest {
    private final BookingService bookingService;

    public UserBookingsRest(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public Page<BookingResponse> get(
            @CurrentUser AuthUser user,
            @Valid PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:DESC") String[] sort,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort, "insertedAt"));
        return bookingService.findForUser(user.getId(), pageable, locale);
    }
}

