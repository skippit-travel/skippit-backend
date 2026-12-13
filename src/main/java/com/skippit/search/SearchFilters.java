package com.skippit.search;

import com.skippit.location.GeoRef;
import com.skippit.reference.LicenceType;
import com.skippit.skipper.CrewType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class SearchFilters implements Serializable {
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    private List<LicenceType> licenceTypes = new ArrayList<>();
    private List<CrewType> types = new ArrayList<>();
    private List<String> languages = new ArrayList<>();
    @Pattern(regexp = GeoRef.PATTERN)
    private String place;
    @Min(0)
    private Integer priceFrom;

    @Min(0)
    private Integer priceTo;
}
