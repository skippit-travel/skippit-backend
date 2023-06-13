package com.tnt.skipper.dto.product.yacht;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder(toBuilder = true)
public class YachtPriceDto implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private Long id;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Float price;
    private String currency;
    private String type;
    private List<Long> locationIds;
}
