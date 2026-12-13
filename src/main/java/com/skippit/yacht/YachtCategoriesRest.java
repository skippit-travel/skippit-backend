package com.skippit.yacht;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/commons/yacht-categories")
public class YachtCategoriesRest {
    private final YachtService yachtService;

    public YachtCategoriesRest(YachtService yachtService) {
        this.yachtService = yachtService;
    }

    @GetMapping
    public List<YachtCategoryResponse> list(@RequestParam(defaultValue = "en") Locale locale) {
        return yachtService.categories(locale);
    }
}
