package com.skippit.rest.admin.email;

import com.skippit.dto.email.EmailTemplateDto;
import com.skippit.model.base.Status;
import com.skippit.model.email.EmailTemplate;
import com.skippit.service.email.EmailTemplateService;
import com.skippit.transform.email.TransformEmailTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.io.Serializable;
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
    public ResponseEntity<List<EmailTemplateDto>> get() {
        List<EmailTemplateDto> dtos = emailTemplateService
                .findAllByStatus(Status.ACTIVE)
                .stream()
                .map(TransformEmailTemplate::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmailTemplateDto> get(@PathVariable Long id) {
        if ( id == null ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new EmailTemplateDto());
        }

        EmailTemplate template = emailTemplateService.findOne(id);
        if ( template == null ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new EmailTemplateDto());
        }

        EmailTemplateDto dto = TransformEmailTemplate.toDto(template);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<EmailTemplateDto> post(@RequestBody @Valid EmailTemplateDto dto) {
        if ( dto.getId() == null ) {
            EmailTemplate conflictTemplate = emailTemplateService.findOneByEvent(dto.getEvent());
            if ( conflictTemplate != null ) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(new EmailTemplateDto());
            }
        }

        EmailTemplate template = TransformEmailTemplate.fromDto(dto);
        template = emailTemplateService.save(template);
        return ResponseEntity.ok(TransformEmailTemplate.toDto(template));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Serializable> delete(@PathVariable Long id) {
        emailTemplateService.delete(id);
        return ResponseEntity.ok("");
    }
}
