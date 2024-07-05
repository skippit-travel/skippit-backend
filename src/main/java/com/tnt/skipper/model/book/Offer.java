package com.tnt.skipper.model.book;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class Offer implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private Integer eurocents;
    private Integer commission;
    private Integer vat;
    private Integer total;
}
