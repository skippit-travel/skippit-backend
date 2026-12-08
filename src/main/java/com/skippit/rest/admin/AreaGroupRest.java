package com.skippit.rest.admin;

import com.skippit.dto.area.AreaGroupDto;
import com.skippit.model.area.AreaGroup;
import com.skippit.service.area.AreaGroupService;
import com.skippit.transform.area.TransformAreaGroup;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<AreaGroupDto>> get() {
        List<AreaGroupDto> areaGroups = areaGroupService
                .findAll()
                .stream()
                .map(TransformAreaGroup::toDtoAdmin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(areaGroups);
    }

    @PutMapping
    public ResponseEntity<Object> put(@RequestBody List<AreaGroupDto> dtos) {
        logger.info("Admin: Saving AreaGroups");

        if ( !ListUtils.isEmpty(dtos) ) {
            List<AreaGroup> toBeSaved = dtos
                    .stream()
                    .map(TransformAreaGroup::fromDtoAdmin)
                    .collect(Collectors.toList());
            areaGroupService.save(toBeSaved);
        }

        List<AreaGroupDto> saved = areaGroupService
                .findAll()
                .stream()
                .map(TransformAreaGroup::toDtoAdmin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        areaGroupService.delete(id);
        return ResponseEntity.ok("");
    }
}
