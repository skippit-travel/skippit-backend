package com.tnt.skipper.dto.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CancellationDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private LocalDate fullRefundDate;
    private LocalDate partialRefundDate;
}
