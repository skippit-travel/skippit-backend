package com.skippit.dto.filters;

import lombok.Data;

import java.io.Serializable;

@Data
public class PageFilters implements Serializable {
    private Integer page = 0;
    private Integer size = 10;
    private String[] sort = {"insertedAt:DESC"};
}
