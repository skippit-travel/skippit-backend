package com.skippit.payment;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class Payout implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    @Column(name = "payout_amount")
    private Integer amount;

    @Column(name = "payout_holder_name")
    private String holderName;

    @Column(name = "payout_iban")
    private String iban;

    @Column(name = "payout_paid_at")
    private LocalDateTime paidAt;
}
