package com.tnt.skipper.dto.book;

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
    private Long eurocents;
    private Long commission;
    private Long vat;
    private Long total;
}


