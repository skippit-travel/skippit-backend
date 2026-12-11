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
    public AdminAreaGroupResponse post(@RequestBody AdminAreaGroupDto dto) {
        logger.info("Admin: Creating AreaGroup");

        return AdminAreaGroupResponse.from(areaGroupService.save(TransformAreaGroup.fromDtoAdmin(null, dto)));
    }

    @PutMapping("/{id}")
    public AdminAreaGroupResponse put(@PathVariable Long id, @RequestBody AdminAreaGroupDto dto) {
        logger.info("Admin: Updating AreaGroup {}", id);

        return AdminAreaGroupResponse.from(areaGroupService.update(TransformAreaGroup.fromDtoAdmin(id, dto)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        areaGroupService.softDelete(id);
    }
}
