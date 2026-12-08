package com.skippit.reference;

import com.skippit.common.ListUtils;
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

    @PutMapping
    public List<AdminLanguageResponse> put(@RequestBody List<LanguageDto> dtos) {
        logger.info("Admin: Creating new languages");

        if ( !ListUtils.isEmpty(dtos) ) {
            List<Language> toBeSaved = dtos.stream()
                    .map(TransformLanguage::fromDtoAdmin)
                    .toList();
            languageService.save(toBeSaved);
        }

        return languageService.findAll()
                .stream()
                .map(AdminLanguageResponse::from)
                .toList();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        languageService.softDelete(id);
    }
}
