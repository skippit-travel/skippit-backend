package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class NAUSYS_RestYachtPrice {
    private Long id;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate dateFrom;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate dateTo;
    private Float price;
    private String currency;
    private String type;
    private List<Long> locationsId;
}
