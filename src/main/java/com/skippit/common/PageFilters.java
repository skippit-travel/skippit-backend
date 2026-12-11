package com.skippit.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

@Data
public class PageFilters implements Serializable {
    private static final int MAX_SIZE = 100;

    @Min(0)
    @Max(Integer.MAX_VALUE / MAX_SIZE)
    private int page = 0;

    @Min(1)
    @Max(MAX_SIZE)
    private int size = 10;

    private String[] sort = {"insertedAt:DESC"};
}
