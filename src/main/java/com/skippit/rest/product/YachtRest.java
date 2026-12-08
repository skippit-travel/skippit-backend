package com.skippit.rest.product;


import com.skippit.dto.product.yacht.YachtDetailsResponse;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.service.product.yacht.YachtService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "/api/product/yachts")
public class YachtRest {
    private final YachtService yachtService;

    public YachtRest(YachtService yachtService) {
        this.yachtService = yachtService;
    }

    @GetMapping("/{id}")
    public YachtDetailsResponse get(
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
        return YachtDetailsResponse.from(yacht);
    }
}
