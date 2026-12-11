package com.skippit.location;

public class TransformArea {
    private TransformArea() {}

    public static Area fromDtoAdmin(Long id, AreaDto dto) {
        Area ent = new Area();
        ent.setId(id);
        ent.setStatus(dto.status());
        ent.setCode(dto.code());
        ent.setOrder(dto.order());
        ent.setIsPort(dto.isPort());
        ent.setKeywords(dto.keywords());
        ent.setAreaGroup(TransformAreaGroup.get(dto.areaGroup().id()));
        return ent;
    }
}
