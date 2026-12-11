package com.skippit.nausys.dto;

import lombok.Data;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.LocalDate;

@Data
public class NAUSYS_RestOccupancyReservation {
    private Long id;
    private Long yachtId;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate periodFrom;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate periodTo;
}
