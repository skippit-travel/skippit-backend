package com.skippit.nausys;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
public class LastNausysSyncDto implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private LocalDateTime commons;
    private LocalDateTime yachts;
    private LocalDateTime reservations;
}
