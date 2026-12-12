package com.skippit.location;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.regex.Pattern;

public record GeoRef(boolean country, long id) {
    public static final String PATTERN = "(country|place):[1-9][0-9]{0,17}";
    private static final Pattern SYNTAX = Pattern.compile(PATTERN);

    public static GeoRef parse(String text) {
        if (text == null || !SYNTAX.matcher(text).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid place reference");
        }
        String[] parts = text.split(":");
        return new GeoRef(parts[0].equals("country"), Long.parseLong(parts[1]));
    }

    public static GeoRef of(Country country) {
        return new GeoRef(true, country.getId());
    }

    public static GeoRef of(Place place) {
        return new GeoRef(false, place.getId());
    }

    @Override
    public String toString() {
        return (country ? "country:" : "place:") + id;
    }
}
