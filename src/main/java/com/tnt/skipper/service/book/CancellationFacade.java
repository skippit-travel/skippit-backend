package com.tnt.skipper.service.book;

import com.tnt.skipper.model.book.Cancellation;
import com.tnt.skipper.utils.booking.CancellationUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service(CancellationFacade.SPRING_KEY)
public class CancellationFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.CancellationFacade";

    public Cancellation create(LocalDate date) {
        return new Cancellation(
            CancellationUtils.calculateFullRefundDate(date),
            CancellationUtils.calculatePartialRefundDate(date)
        );
    }
}
