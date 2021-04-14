package com.tnt.skipper.dto.book;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfferDto implements Serializable {
    private Long eurocents;
}


