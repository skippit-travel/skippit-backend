package com.skippit.service.book;

import com.skippit.model.book.Cancellation;
import com.skippit.utils.booking.CancellationUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service(CancellationFacade.SPRING_KEY)
public class CancellationFacade {
    public static final String SPRING_KEY = "com.skippit.service.book.CancellationFacade";

    public Cancellation create(LocalDate date) {
        return new Cancellation(
            CancellationUtils.calculateFullRefundDate(date),
            CancellationUtils.calculatePartialRefundDate(date)
        );
    }
}
