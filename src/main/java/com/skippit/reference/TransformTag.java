package com.skippit.reference;

import com.skippit.common.Status;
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

    public static Tag get(Long id) {
        Tag entity = new Tag();
        entity.setId(id);
        return entity;
    }

    public static Tag fromDtoAdmin(Long id, AdminTagDto dto) {
        Tag entity = new Tag();
        entity.setId(id);
        entity.setStatus(dto.status());
        entity.setTitle(StringUtils.trimWhitespace(dto.title()));
        return entity;
    }
}
