package com.skippit.payment;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingRepository;
import com.skippit.booking.PaymentStatus;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.settings.SkippitSettingsService;
import com.skippit.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PayoutService {
    private final BookingRepository bookingRepository;
    private final PayoutOptionRepository payoutOptionRepository;
    private final SkippitSettingsService skippitSettingsService;

    public PayoutService(BookingRepository bookingRepository, PayoutOptionRepository payoutOptionRepository, SkippitSettingsService skippitSettingsService) {
        this.bookingRepository = bookingRepository;
        this.payoutOptionRepository = payoutOptionRepository;
        this.skippitSettingsService = skippitSettingsService;
    }

    @Transactional(readOnly = true)
    public List<AdminPayoutResponse> findAll() {
        return bookingRepository.findAllByStatusAndPaymentStatusOrderByTo(Status.ACTIVE, PaymentStatus.PAYMENT_CONFIRMED)
                .stream()
                .filter(booking -> booking.ownerShare() > 0)
                .map(booking -> AdminPayoutResponse.of(booking, dueDate(booking), isDue(booking), account(booking)))
                .toList();
    }

    public void update(Long bookingId, PayoutDto dto) {
        Booking booking = bookingRepository.findForUpdateById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!dto.paid()) {
            booking.setPayout(null);
            return;
        }
        if (!isDue(booking)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        PayoutOption account = account(booking);
        booking.setPayout(new Payout(
                booking.ownerShare(),
                account != null ? account.getHolderName() : null,
                account != null ? account.getIban() : null,
                LocalDateTime.now()
        ));
    }

    private PayoutOption account(Booking booking) {
        User owner = booking.getProduct().getUser();
        return owner == null ? null : payoutOptionRepository.findFirstByUserIdAndStatusOrderByIdDesc(owner.getId(), Status.ACTIVE).orElse(null);
    }

    private LocalDate dueDate(Booking booking) {
        return booking.getTo().plusDays(skippitSettingsService.settings().getPayoutDelayDays());
    }

    private boolean isDue(Booking booking) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        return booking.getPayout() == null && booking.ownerShare() > 0 && !dueDate(booking).isAfter(today);
    }
}
