package com.skippit.reference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    public List<AdminTagResponse> get() {
        return tagService
                .findAll()
                .stream()
                .map(AdminTagResponse::from)
                .collect(Collectors.toList());
    }

    @PostMapping
    public AdminTagResponse post(@RequestBody TagDto dto) {
        logger.info("Admin: Creating Tag");
        dto.setId(null);

        return AdminTagResponse.from(tagService.save(TransformTag.fromDtoAdmin(dto)));
    }

    @PutMapping("/{id}")
    public AdminTagResponse put(@PathVariable Long id, @RequestBody TagDto dto) {
        logger.info("Admin: Updating Tag {}", id);
        dto.setId(id);

        return AdminTagResponse.from(tagService.update(TransformTag.fromDtoAdmin(dto)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        tagService.softDelete(id);
    }
}
