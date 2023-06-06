package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class NAUSYS_RestSeason {
    private Long id;
    private Long charterCompanyId;
    private String season;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate from;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate to;
    private Boolean defaultSeason;
    private List<Long> locationsId;
}
