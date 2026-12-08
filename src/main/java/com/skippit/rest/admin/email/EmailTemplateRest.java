package com.skippit.rest.admin.email;

import com.skippit.dto.email.EmailTemplateDto;
import com.skippit.dto.email.EmailTemplateResponse;
import com.skippit.model.base.Status;
import com.skippit.model.email.EmailTemplate;
import com.skippit.service.email.EmailTemplateService;
import com.skippit.transform.email.TransformEmailTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/admin/email/templates")
public class EmailTemplateRest {
    private final EmailTemplateService emailTemplateService;

    public EmailTemplateRest(EmailTemplateService emailTemplateService) {
        this.emailTemplateService = emailTemplateService;
    }

    @GetMapping
    public List<EmailTemplateResponse> get() {
        return emailTemplateService
                .findAllByStatus(Status.ACTIVE)
                .stream()
                .map(EmailTemplateResponse::from)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public EmailTemplateResponse get(@PathVariable Long id) {
        return emailTemplateService.findWithTranslations(id)
                .map(EmailTemplateResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public EmailTemplateResponse post(@RequestBody @Valid EmailTemplateDto dto) {
        if ( dto.getId() == null ) {
            EmailTemplate conflictTemplate = emailTemplateService.findOneByEvent(dto.getEvent());
            if ( conflictTemplate != null ) {
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            }
        }

        EmailTemplate template = TransformEmailTemplate.fromDto(dto);
        template = emailTemplateService.save(template);
        return EmailTemplateResponse.from(template);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        emailTemplateService.softDelete(id);
    }
}
