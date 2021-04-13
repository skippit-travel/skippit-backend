package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.model.general.Tag;
import com.tnt.skipper.service.general.TagService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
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
	private final ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param tagService TagService
	 * @param errorMessageService ErrorMessageService
	 */
	public TagRest(TagService tagService, ErrorMessageService errorMessageService) {
		this.tagService = tagService;
		this.errorMessageService = errorMessageService;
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
	 * @param user Logged in user
	 * @param dtos List of all Tags after the save
	 * @return
	 */
	@PutMapping
	public ResponseEntity<Object> put(@CurrentUser AuthUser user, @RequestBody List<TagDto> dtos) {
		logger.info("Admin: Saving Tags");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post Tags");
			ErrorDto error = errorMessageService.getError("error.forbidden");
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(error);
		}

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
