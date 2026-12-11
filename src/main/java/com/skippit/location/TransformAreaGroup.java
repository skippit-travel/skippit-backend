package com.skippit.location;

import com.skippit.common.Status;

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

    public static AreaGroup get(Long id) {
        return AreaGroup.builder().id(id).build();
    }

    public static AreaGroup fromDtoAdmin(Long id, AdminAreaGroupDto dto) {
        AreaGroup ent = new AreaGroup();
        ent.setId(id);
        ent.setStatus(dto.status());
        ent.setCode(dto.code());
        return ent;
    }
}
