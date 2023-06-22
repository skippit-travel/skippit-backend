package com.tnt.skipper.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Converter(autoApply = true)
public class LocalDateListConverter implements AttributeConverter<Set<LocalDate>, List<String>> {

    private static final String DATE_SEPARATOR = "-";

    @Override
    public List<String> convertToDatabaseColumn(Set<LocalDate> attribute) {
        return attribute.stream()
                .map(LocalDate::toString)
                .toList();
    }

    @Override
    public Set<LocalDate> convertToEntityAttribute(List<String> dbData) {
        return dbData.stream()
                .map(LocalDate::parse)
                .collect(Collectors.toSet());
    }
}
