package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.time.LocalDate;

@Data
public class NAUSYS_RestOneWayPeriod {
    private Long id;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate periodFrom;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate periodTo;
    private Long baseId;
    private Long locationId;
}
