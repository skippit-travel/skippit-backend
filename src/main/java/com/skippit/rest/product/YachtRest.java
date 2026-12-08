package com.skippit.rest.product;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.yacht.YachtDto;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.service.product.yacht.YachtService;
import com.skippit.transform.product.yacht.TransformYacht;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/product/yachts")
public class YachtRest {
    private final MediaUrls mediaUrls;

    private final YachtService yachtService;

    public YachtRest(YachtService yachtService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.yachtService = yachtService;
    }

    @GetMapping("/{id}")
    public YachtDto get(
            @PathVariable Long id,
            @RequestParam(value = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(value = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        Yacht yacht = yachtService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return TransformYacht.toDto(yacht, from, to, mediaUrls);
    }
}
