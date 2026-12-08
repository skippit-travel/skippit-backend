package com.skippit.dto.email;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.skippit.model.email.EmailTemplateTest;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmailTemplateTestResponse(String email, ArrayNode params) {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static EmailTemplateTestResponse from(EmailTemplateTest test) {
        if (test == null) return null;
        try {
            return new EmailTemplateTestResponse(test.getEmail(), MAPPER.readValue(test.getParams(), ArrayNode.class));
        }
        catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }
}
