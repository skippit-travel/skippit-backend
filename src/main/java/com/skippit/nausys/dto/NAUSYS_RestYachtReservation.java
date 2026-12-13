package com.skippit.nausys.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class NAUSYS_RestYachtReservation {
    private String status;
    private Integer errorCode;
    private Long id;
    private String uuid;
    private String reservationStatus;
    private String periodFrom;
    private String periodTo;
    private String optionTill;
    private BigDecimal agencyPrice;
    private String currency;
    private String paymentCurrency;
    private Boolean approved;
}
