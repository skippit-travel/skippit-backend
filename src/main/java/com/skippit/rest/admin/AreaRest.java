package com.skippit.rest.admin;

import com.skippit.dto.area.AreaDto;
import com.skippit.model.area.Area;
import com.skippit.service.area.AreaService;
import com.skippit.transform.area.TransformArea;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/admin/areas")
public class AreaRest {
    private final Logger logger = LoggerFactory.getLogger(AreaRest.class);

    private final AreaService areaService;

    public AreaRest(AreaService areaService) {
        this.areaService = areaService;
    }

    @GetMapping
    public ResponseEntity<List<AreaDto>> get() {
        List<AreaDto> areas = areaService
                .findAll()
                .stream()
                .map(TransformArea::toDtoAdmin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(areas);
    }

    @PutMapping
    public ResponseEntity<Object> put(@RequestBody List<AreaDto> dtos) {
        logger.info("Admin: Saving Areas");

        if ( !ListUtils.isEmpty(dtos) ) {
            List<Area> toBeSaved = dtos.stream()
                    .map(TransformArea::fromDtoAdmin)
                    .collect(Collectors.toList());
            areaService.save(toBeSaved);
        }

        List<AreaDto> saved = areaService
                .findAll()
                .stream()
                .map(TransformArea::toDtoAdmin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        areaService.delete(id);
        return ResponseEntity.ok("");
    }
}
