package com.skippit.email;

import com.skippit.common.Status;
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
        if ( emailTemplateService.findOneByEvent(dto.getEvent()) != null ) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        dto.setId(null);

        EmailTemplate template = emailTemplateService.save(TransformEmailTemplate.fromDto(dto));
        return EmailTemplateResponse.from(template);
    }

    @PutMapping("/{id}")
    public EmailTemplateResponse put(@PathVariable Long id, @RequestBody @Valid EmailTemplateDto dto) {
        dto.setId(id);

        EmailTemplate template = emailTemplateService.update(TransformEmailTemplate.fromDto(dto));
        return EmailTemplateResponse.from(template);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        emailTemplateService.softDelete(id);
    }
}
