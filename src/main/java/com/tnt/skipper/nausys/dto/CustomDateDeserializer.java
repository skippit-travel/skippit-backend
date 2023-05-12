package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.io.Serial;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

class CustomDateDeserializer extends StdDeserializer<LocalDate> {
    @Serial
    private static final long serialVersionUID = 1L;

    public CustomDateDeserializer() {
        this(null);
    }
    public CustomDateDeserializer(Class<LocalDate> t) {
        super(t);
    }
    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String date = parser.getText();
        return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }
}