package com.skippit.transform.area;

import com.skippit.dto.area.AreaGroupDto;
import com.skippit.model.area.AreaGroup;
import com.skippit.model.base.Status;

import java.util.stream.Collectors;

public class TransformAreaGroup {
    private TransformAreaGroup() {}

    public static AreaGroup get(Long id, String code) {
        var group = new AreaGroup();
        group.setStatus(Status.ACTIVE);
        group.setId(id);
        group.setCode(code);
        return group;
    }

    public static AreaGroupDto toDtoPublic(AreaGroup ent) {
        AreaGroupDto dto = new AreaGroupDto();
        dto.setId(ent.getId());
        dto.setCode(ent.getCode());
        return dto;
    }

    public static AreaGroup fromDto(AreaGroupDto dto) {
        return fromDto(dto, false);
    }

    public static AreaGroup fromDto(AreaGroupDto dto, boolean ignoreAreas) {
        return AreaGroup.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .areas(!ignoreAreas
                    ? dto.getAreas()
                        .stream()
                        .map(area -> TransformArea.fromDto(area, true))
                        .collect(Collectors.toSet())
                    : null
                )
                .build();
    }

    public static AreaGroup fromDtoAdmin(AreaGroupDto dto) {
        AreaGroup ent = new AreaGroup();
        ent.setId(dto.getId());
        ent.setStatus(dto.getStatus());
        ent.setCode(dto.getCode());
        return ent;
    }

    public static AreaGroupDto toDtoAdmin(AreaGroup ent) {
        if ( ent == null ) return null;
        AreaGroupDto dto = new AreaGroupDto();
        dto.setId(ent.getId());
        dto.setStatus(ent.getStatus());
        dto.setCode(ent.getCode());
        // Do not try to transform areas here,
        // because it'll create a cycle and stack overflow as a result
        return dto;
    }
}
