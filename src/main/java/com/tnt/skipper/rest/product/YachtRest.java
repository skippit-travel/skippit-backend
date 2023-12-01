package com.tnt.skipper.rest.product;

import com.tnt.skipper.dto.product.yacht.YachtDto;
import com.tnt.skipper.model.product.yacht.Yacht;
import com.tnt.skipper.nausys.util.transform.TransformYacht;
import com.tnt.skipper.service.product.yacht.YachtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/product/yachts")
public class YachtRest {

    private final YachtService yachtService;

    /**
     * Constructor
     *
     * @param yachtService YachtService
     */
    @Autowired
    public YachtRest(YachtService yachtService) {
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
        return ResponseEntity.ok(TransformYacht.toDto(yacht, from, to));
    }
}
