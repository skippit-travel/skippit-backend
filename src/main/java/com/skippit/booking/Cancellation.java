package com.skippit.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class Cancellation implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    @Column(name = "full_refund_date")
    private LocalDate fullRefundDate;

    @Column(name = "partial_refund_date")
    private LocalDate partialRefundDate;

    @Column(name = "partial_refund_percent")
    private Integer partialRefundPercent;

    public int refund(int paid, LocalDate today) {
        if (!today.isAfter(fullRefundDate)) {
            return paid;
        }
        if (!today.isAfter(partialRefundDate)) {
            return (int) ((long) paid * partialRefundPercent / 100);
        }
        return 0;
    }
}
