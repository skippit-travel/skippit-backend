package com.tnt.skipper.transform.general;

import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.general.Tag;
import org.springframework.util.StringUtils;

/**
 * @author TnT
 */
public class TransformTag {

	/**
	 * Private constructor to hide the public implicit one
	 */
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
