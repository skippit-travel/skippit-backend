package com.skippit.dto.filters;

import com.skippit.model.product.skipper.SkipperType;
import com.skippit.model.qualification.LicenceType;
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
    private List<SkipperType> types = new ArrayList<>();
    private List<String> languages = new ArrayList<>();
    private List<String> locations = new ArrayList<>();
    private Integer priceFrom;
    private Integer priceTo;
}
