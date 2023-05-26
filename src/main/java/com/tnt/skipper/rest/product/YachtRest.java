package com.tnt.skipper.rest.product;

import com.tnt.skipper.dto.product.yacht.YachtDto;
import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.nausys.util.transform.TransformYacht;
import com.tnt.skipper.service.product.YachtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/yachts")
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
    public ResponseEntity<YachtDto> get(@PathVariable Long id) {
        Yacht yacht = yachtService.findOne(id);
        if (yacht == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(TransformYacht.toDto(yacht));
    }
}
