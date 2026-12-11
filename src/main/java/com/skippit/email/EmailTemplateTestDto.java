package com.skippit.email;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.node.ArrayNode;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Locale;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailTemplateTestDto implements Serializable {
    @NotEmpty(message = "email.template.test.email.null")
    private String email;
    private Locale locale;
    @NotNull(message = "email.template.test.params.null")
    private ArrayNode params;
}
