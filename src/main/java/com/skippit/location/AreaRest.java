package com.skippit.location;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    public List<AdminAreaResponse> get() {
        return areaService
                .findAll()
                .stream()
                .map(AdminAreaResponse::from)
                .collect(Collectors.toList());
    }

    @PostMapping
    public AdminAreaResponse post(@RequestBody AreaDto dto) {
        logger.info("Admin: Creating Area");
        dto.setId(null);

        return AdminAreaResponse.from(areaService.create(TransformArea.fromDtoAdmin(dto)));
    }

    @PutMapping("/{id}")
    public AdminAreaResponse put(@PathVariable Long id, @RequestBody AreaDto dto) {
        logger.info("Admin: Updating Area {}", id);
        dto.setId(id);

        return AdminAreaResponse.from(areaService.update(TransformArea.fromDtoAdmin(dto)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        areaService.softDelete(id);
    }
}
