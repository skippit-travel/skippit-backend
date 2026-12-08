package com.skippit.transform.general;

import com.skippit.dto.general.TagDto;
import com.skippit.model.base.Status;
import com.skippit.model.general.Tag;
import org.springframework.util.StringUtils;

public class TransformTag {
    private TransformTag() {}

    public static Tag get(Long id, String title) {
        var tag = new Tag();
        tag.setStatus(Status.ACTIVE);
        tag.setId(id);
        tag.setTitle(title);
        return tag;
    }

    public static TagDto toDto(Tag tag) {
        return TagDto.builder()
                .id(tag.getId())
                .title(tag.getTitle())
                .build();
    }

    public static Tag fromDto(TagDto dto) {
        Tag entity = new Tag();
        entity.setId(dto.getId());
        entity.setTitle(dto.getTitle());
        return entity;
    }

    public static TagDto toDtoAdmin(Tag ent) {
        TagDto dto = new TagDto();
        dto.setId(ent.getId());
        dto.setStatus(ent.getStatus());
        dto.setTitle(ent.getTitle());
        return dto;
    }

    public static Tag fromDtoAdmin(TagDto dto) {
        Tag entity = new Tag();
        entity.setId(dto.getId());
        entity.setStatus(dto.getStatus());
        entity.setTitle(StringUtils.trimWhitespace(dto.getTitle()));
        return entity;
    }
}
