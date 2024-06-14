package com.tnt.skipper.dto.filters;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class CursorPageable implements Serializable {
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private ZonedDateTime cursor;
    private Integer size = 10;
    private String[] sort = {"insertedAt:DESC"};
}
