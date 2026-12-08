package com.skippit.nausys.dto;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

class CustomDateDeserializer extends StdDeserializer<LocalDate> {
    public CustomDateDeserializer() {
        this(null);
    }
    public CustomDateDeserializer(Class<LocalDate> t) {
        super(t);
    }
    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) {
        String date = parser.getString();
        return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }
}
