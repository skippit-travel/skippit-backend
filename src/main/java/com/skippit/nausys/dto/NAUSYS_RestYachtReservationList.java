package com.skippit.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYachtReservationList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestYachtReservation> reservations;
}
