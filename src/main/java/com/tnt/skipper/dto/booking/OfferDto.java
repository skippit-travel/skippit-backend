package com.tnt.skipper.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferDto implements Serializable {
    private Integer eurocents;
    private Integer commission;
    private Integer vat;
    private Integer total;
}


