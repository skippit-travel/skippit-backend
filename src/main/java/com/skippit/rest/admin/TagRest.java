package com.skippit.rest.admin;

import com.skippit.dto.general.TagDto;
import com.skippit.model.general.Tag;
import com.skippit.service.general.TagService;
import com.skippit.transform.general.TransformTag;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/tags")
public class TagRest {
	private final Logger logger = LoggerFactory.getLogger(TagRest.class);

	private final TagService tagService;

	/**
	 * Constructor
	 *
	 * @param tagService TagService
	 */
	public TagRest(TagService tagService) {
		this.tagService = tagService;
	}

	/**
	 * Get all Tags from database
	 *
	 * @return List of all Tags
	 */
	@GetMapping
	public ResponseEntity<List<TagDto>> get() {
		List<TagDto> tags = tagService
				.findAll()
				.stream()
				.map(TransformTag::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(tags);
	}

	/**
	 * Save a list of Tags
	 *
	 * @param dtos List of all Tags after the save
	 * @return
	 */
	@PutMapping
	public ResponseEntity<Object> put(@RequestBody List<TagDto> dtos) {
		logger.info("Admin: Saving Tags");

		// Save the tags
		if ( !ListUtils.isEmpty(dtos) ) {
			List<Tag> toBeSaved = dtos.stream()
					.map(TransformTag::fromDtoAdmin)
					.collect(Collectors.toList());
			tagService.save(toBeSaved);
		}

		// Prepare and send the response
		List<TagDto> saved = tagService
				.findAll()
				.stream()
				.map(TransformTag::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(saved);
	}

	/**
	 *
	 * @param id ID of tag to delete
	 * @return Delete response
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		tagService.delete(id);
		return ResponseEntity.ok("");
	}
}
