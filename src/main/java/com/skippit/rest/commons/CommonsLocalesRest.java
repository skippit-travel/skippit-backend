package com.skippit.rest.commons;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/commons/locales")
public class CommonsLocalesRest {
    @GetMapping
    public List<Locale> get() {
        return Arrays.asList(
                Locale.ENGLISH,
                Locale.of("el")
        );
    }
}
