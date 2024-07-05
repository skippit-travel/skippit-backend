package com.tnt.skipper.model.book;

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
}
