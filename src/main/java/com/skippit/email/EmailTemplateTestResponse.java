package com.skippit.email;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmailTemplateTestResponse(String email, ArrayNode params) {
    private static final JsonMapper MAPPER = JsonMapper.shared();

    public static EmailTemplateTestResponse from(EmailTemplateTest test) {
        if (test == null) return null;
        try {
            return new EmailTemplateTestResponse(test.getEmail(), MAPPER.readValue(test.getParams(), ArrayNode.class));
        }
        catch (JacksonException e) {
            e.printStackTrace();
            return null;
        }
    }
}
