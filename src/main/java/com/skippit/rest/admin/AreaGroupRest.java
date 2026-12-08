package com.skippit.rest.admin;

import com.skippit.dto.area.AdminAreaGroupResponse;
import com.skippit.dto.area.AreaGroupDto;
import com.skippit.model.area.AreaGroup;
import com.skippit.service.area.AreaGroupService;
import com.skippit.transform.area.TransformAreaGroup;
import com.skippit.utils.ListUtils;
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

    @PutMapping
    public List<AdminAreaGroupResponse> put(@RequestBody List<AreaGroupDto> dtos) {
        logger.info("Admin: Saving AreaGroups");

        if ( !ListUtils.isEmpty(dtos) ) {
            List<AreaGroup> toBeSaved = dtos
                    .stream()
                    .map(TransformAreaGroup::fromDtoAdmin)
                    .collect(Collectors.toList());
            areaGroupService.save(toBeSaved);
        }

        return areaGroupService
                .findAll()
                .stream()
                .map(AdminAreaGroupResponse::from)
                .collect(Collectors.toList());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        areaGroupService.softDelete(id);
    }
}
