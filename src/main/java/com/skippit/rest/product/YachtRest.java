package com.skippit.rest.product;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.yacht.YachtDto;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.service.product.yacht.YachtService;
import com.skippit.transform.product.yacht.TransformYacht;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/product/yachts")
public class YachtRest {
    private final MediaUrls mediaUrls;


    private final YachtService yachtService;

    /**
     * Constructor
     *
     * @param yachtService YachtService
     */
    @Autowired
    public YachtRest(YachtService yachtService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.yachtService = yachtService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<YachtDto> get(
            @PathVariable Long id,
            @RequestParam(value = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(value = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        Yacht yacht = yachtService.findOne(id);
        if (yacht == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(TransformYacht.toDto(yacht, from, to, mediaUrls));
    }
}
