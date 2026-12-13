package com.skippit.search;

import com.skippit.location.GeoRef;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class YachtSearchFilters implements Serializable {
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    @Pattern(regexp = GeoRef.PATTERN)
    private String place;

    @Min(1)
    private Integer guests;

    private List<Long> categories = new ArrayList<>();

    @Min(0)
    private Integer priceFrom;

    @Min(0)
    private Integer priceTo;
}
