package com.tnt.skipper.transform.booking;

import com.tnt.skipper.dto.booking.CancellationDto;
import com.tnt.skipper.model.book.Cancellation;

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
