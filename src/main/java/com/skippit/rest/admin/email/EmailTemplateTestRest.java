package com.skippit.rest.admin.email;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import com.skippit.config.SkippitProperties;
import com.skippit.dto.email.EmailTemplateTestDto;
import com.skippit.model.email.EmailTemplate;
import com.skippit.service.email.EmailService;
import com.skippit.service.email.EmailTemplateService;
import com.skippit.transform.email.TransformEmailTemplateTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping(value = "/api/admin/email/templates/test")
public class EmailTemplateTestRest {
    private final String noreply;
    private final EmailService emailService;
    private final EmailTemplateService emailTemplateService;

    public EmailTemplateTestRest(EmailService emailService, EmailTemplateService emailTemplateService,
                                 SkippitProperties skippitProperties) {
        this.noreply = skippitProperties.getEmail().getNoreply();
        this.emailService = emailService;
        this.emailTemplateService = emailTemplateService;
    }

    @PutMapping("/{id}")
    public EmailTemplate put(@PathVariable Long id, @RequestBody EmailTemplateTestDto dto) {
        EmailTemplate template = emailTemplateService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        template.setTest(TransformEmailTemplateTest.fromDto(dto));
        return emailTemplateService.save(template);
    }

    @PostMapping("/{id}")
    public void post(
            @PathVariable Long id,
            @RequestBody @Valid EmailTemplateTestDto dto
    ) {
        EmailTemplate template = emailTemplateService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Map<String, Object> params = new HashMap<>();
        for ( JsonNode param : dto.getParams() ) {
            String paramKey = param.get("key").asText();

            if ( JsonNodeType.ARRAY.equals(param.get("value").getNodeType()) ) {
                List<String> paramValue = StreamSupport
                        .stream(param.get("value").spliterator(), false)
                        .map(JsonNode::asText)
                        .collect(Collectors.toList());
                params.put(paramKey, paramValue);
            }
            else {
                String paramValue = param.get("value").asText();
                params.put(paramKey, paramValue);
            }
        }

        emailService.send(
                noreply,
                new String[] { dto.getEmail() },
                template.getSubject(dto.getLocale()),
                template.getBody(dto.getLocale()),
                params
        );
    }
}
