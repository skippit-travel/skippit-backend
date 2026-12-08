package com.skippit.reference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/languages")
public class LanguageRest {
    private final Logger logger = LoggerFactory.getLogger(LanguageRest.class);

    private final LanguageService languageService;

    public LanguageRest(LanguageService languageService) {
        this.languageService = languageService;
    }

    @GetMapping
    public List<AdminLanguageResponse> get() {
        logger.info("Admin: Fetching all languages");

        return languageService.findAll()
                .stream()
                .map(AdminLanguageResponse::from)
                .toList();
    }

    @PostMapping
    public AdminLanguageResponse post(@RequestBody LanguageDto dto) {
        logger.info("Admin: Creating language");
        dto.setId(null);

        return AdminLanguageResponse.from(languageService.save(TransformLanguage.fromDtoAdmin(dto)));
    }

    @PutMapping("/{id}")
    public AdminLanguageResponse put(@PathVariable Long id, @RequestBody LanguageDto dto) {
        logger.info("Admin: Updating language {}", id);
        dto.setId(id);

        return AdminLanguageResponse.from(languageService.update(TransformLanguage.fromDtoAdmin(dto)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        languageService.softDelete(id);
    }
}
