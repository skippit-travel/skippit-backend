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

@RestController
@RequestMapping(value = "/api/admin/tags")
public class TagRest {
    private final Logger logger = LoggerFactory.getLogger(TagRest.class);

    private final TagService tagService;

    public TagRest(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public ResponseEntity<List<TagDto>> get() {
        List<TagDto> tags = tagService
                .findAll()
                .stream()
                .map(TransformTag::toDtoAdmin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tags);
    }

    @PutMapping
    public ResponseEntity<Object> put(@RequestBody List<TagDto> dtos) {
        logger.info("Admin: Saving Tags");

        if ( !ListUtils.isEmpty(dtos) ) {
            List<Tag> toBeSaved = dtos.stream()
                    .map(TransformTag::fromDtoAdmin)
                    .collect(Collectors.toList());
            tagService.save(toBeSaved);
        }

        List<TagDto> saved = tagService
                .findAll()
                .stream()
                .map(TransformTag::toDtoAdmin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        tagService.delete(id);
        return ResponseEntity.ok("");
    }
}
