package com.skippit.payment;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingRepository;
import com.skippit.booking.PaymentStatus;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.settings.SkippitSettingsService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
                .map(booking -> AdminPayoutResponse.of(booking, dueDate(booking), isDue(booking), account(booking).orElse(null)))
                .toList();
    }

    public void update(Long bookingId, PayoutDto dto) {
        Booking booking = bookingRepository.findForUpdateById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!dto.paid()) {
            booking.setPayout(null);
            return;
        }
        Optional<PayoutOption> account = account(booking);
        String iban = account.map(PayoutOption::getIban).orElse(null);
        boolean transferred = Objects.equals(dto.amount(), booking.ownerShare()) && Objects.equals(dto.iban(), iban);
        if (!isDue(booking) || !transferred) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        String holderName = account.map(PayoutOption::getHolderName).orElse(null);
        booking.setPayout(new Payout(dto.amount(), holderName, iban, LocalDateTime.now()));
    }

    private Optional<PayoutOption> account(Booking booking) {
        return Optional.ofNullable(booking.getProduct().getUser())
                .flatMap(owner -> payoutOptionRepository.findFirstByUserIdAndStatusOrderByIdDesc(owner.getId(), Status.ACTIVE));
    }

    private LocalDate dueDate(Booking booking) {
        return booking.getTo().plusDays(skippitSettingsService.settings().getPayoutDelayDays());
    }

    private boolean isDue(Booking booking) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        return booking.getPayout() == null && booking.ownerShare() > 0 && !dueDate(booking).isAfter(today);
    }
}
