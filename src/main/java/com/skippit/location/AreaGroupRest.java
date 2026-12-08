package com.skippit.location;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/admin/area-groups")
public class AreaGroupRest {
    private final Logger logger = LoggerFactory.getLogger(AreaGroupRest.class);

    private final AreaGroupService areaGroupService;

    public AreaGroupRest(AreaGroupService areaGroupService) {
        this.areaGroupService = areaGroupService;
    }

    @GetMapping
    public List<AdminAreaGroupResponse> get() {
        return areaGroupService
                .findAll()
                .stream()
                .map(AdminAreaGroupResponse::from)
                .collect(Collectors.toList());
    }

    @PostMapping
    public AdminAreaGroupResponse post(@RequestBody AreaGroupDto dto) {
        logger.info("Admin: Creating AreaGroup");
        dto.setId(null);

        return AdminAreaGroupResponse.from(areaGroupService.save(TransformAreaGroup.fromDtoAdmin(dto)));
    }

    @PutMapping("/{id}")
    public AdminAreaGroupResponse put(@PathVariable Long id, @RequestBody AreaGroupDto dto) {
        logger.info("Admin: Updating AreaGroup {}", id);
        dto.setId(id);

        return AdminAreaGroupResponse.from(areaGroupService.update(TransformAreaGroup.fromDtoAdmin(dto)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        areaGroupService.softDelete(id);
    }
}
