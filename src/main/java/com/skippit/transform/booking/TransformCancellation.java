package com.skippit.transform.booking;

import com.skippit.dto.booking.CancellationDto;
import com.skippit.model.book.Cancellation;

public class TransformCancellation {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformCancellation() {}

    /**
     * Converts an instance of Cancellation to CancellationDto.
     *
     * @param cancellation Cancellation
     * @return CancellationDto
     */
    public static CancellationDto toDto(Cancellation cancellation) {
        if (cancellation == null) return null;
        return CancellationDto.builder()
                .fullRefundDate(cancellation.getFullRefundDate())
                .partialRefundDate(cancellation.getPartialRefundDate())
                .build();
    }
}
