package com.skippit.email;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public class TransformEmailTemplateTest {
    private static final JsonMapper MAPPER = JsonMapper.shared();

    private TransformEmailTemplateTest() {}

    public static EmailTemplateTest fromDto(EmailTemplateTestDto dto) {
        if ( dto == null ) return null;
        try {
            EmailTemplateTest test = new EmailTemplateTest();
            test.setEmail(dto.getEmail());
            test.setLocale(dto.getLocale());
            test.setParams(MAPPER.writeValueAsString(dto.getParams()));

            return test;
        }
        catch (JacksonException e) {
            e.printStackTrace();
            return null;
        }
    }
}
