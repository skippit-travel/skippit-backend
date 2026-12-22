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
        return bookingRepository.findAllByStatusAndPaymentStatus(Status.ACTIVE, PaymentStatus.PAYMENT_CONFIRMED)
                .stream()
                .filter(booking -> booking.ownerShare() > 0)
                .map(this::response)
                .toList();
    }

    public void markPaid(Long bookingId, PayoutDto dto) {
        Booking booking = findForUpdate(bookingId);
        Payout payout = owed(booking, account(booking));
        boolean transferred = dto.amount().equals(payout.getAmount()) && Objects.equals(dto.iban(), payout.getIban());
        if (!isDue(booking) || !transferred) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        payout.setPaidAt(LocalDateTime.now());
        booking.setPayout(payout);
    }

    public void undo(Long bookingId) {
        findForUpdate(bookingId).setPayout(null);
    }

    private Booking findForUpdate(Long bookingId) {
        return bookingRepository.findForUpdateById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private AdminPayoutResponse response(Booking booking) {
        Payout paid = booking.getPayout();
        PayoutOption account = paid == null ? account(booking) : new PayoutOption();
        Payout payout = paid == null ? owed(booking, account) : paid;
        return AdminPayoutResponse.of(booking, payout, account, dueDate(booking), isDue(booking));
    }

    private Payout owed(Booking booking, PayoutOption account) {
        return new Payout(booking.ownerShare(), account.getHolderName(), account.getIban(), null);
    }

    private PayoutOption account(Booking booking) {
        return Optional.ofNullable(booking.payee())
                .flatMap(owner -> payoutOptionRepository.findFirstByUserIdAndStatusOrderByIdDesc(owner.getId(), Status.ACTIVE))
                .orElseGet(PayoutOption::new);
    }

    private LocalDate dueDate(Booking booking) {
        return booking.getTo().plusDays(skippitSettingsService.settings().getPayoutDelayDays());
    }

    private boolean isDue(Booking booking) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        return booking.getPayout() == null && booking.ownerShare() > 0 && !booking.awaitsSettlement() && !dueDate(booking).isAfter(today);
    }
}
