package com.skippit.transform.email;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.skippit.dto.email.EmailTemplateTestDto;
import com.skippit.model.email.EmailTemplateTest;

public class TransformEmailTemplateTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TransformEmailTemplateTest() {}

    public static EmailTemplateTestDto toDto(EmailTemplateTest entity) {
        if ( entity == null ) return null;
        try {
            EmailTemplateTestDto dto = new EmailTemplateTestDto();
            dto.setEmail(entity.getEmail());
            dto.setParams(MAPPER.readValue(entity.getParams(), ArrayNode.class));

            return dto;
        }
        catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static EmailTemplateTest fromDto(EmailTemplateTestDto dto) {
        if ( dto == null ) return null;
        try {
            EmailTemplateTest test = new EmailTemplateTest();
            test.setEmail(dto.getEmail());
            test.setLocale(dto.getLocale());
            test.setParams(MAPPER.writeValueAsString(dto.getParams()));

            return test;
        }
        catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }
}
