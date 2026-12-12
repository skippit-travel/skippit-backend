package com.skippit.location;

import com.skippit.product.ProductType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/places")
public class PlacesRest {
    private final GeographyService geographyService;

    public PlacesRest(GeographyService geographyService) {
        this.geographyService = geographyService;
    }

    @GetMapping
    public List<PlaceResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) ProductType product,
            @RequestParam(defaultValue = "false") boolean setup,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return geographyService.search(q, product, setup, locale);
    }

    @GetMapping("/{ref}")
    public PlaceResponse get(@PathVariable String ref, @RequestParam(defaultValue = "en") Locale locale) {
        return geographyService.findOpen(ref, locale).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
