package com.skippit.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;

@Configuration
public class JacksonConfiguration {
    private static final String dateFormat = "yyyy-MM-dd";
    private static final String dateTimeFormat = "yyyy-MM-dd HH:mm:ss";

    @Bean
    public JsonMapperBuilderCustomizer jsonCustomizer() {
        return builder -> builder
            .defaultDateFormat(new SimpleDateFormat(dateTimeFormat))
            .addModule(new SimpleModule()
                .addSerializer(new LocalDateSerializer(DateTimeFormatter.ofPattern(dateFormat)))
                .addSerializer(new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(dateTimeFormat))));
    }
}
