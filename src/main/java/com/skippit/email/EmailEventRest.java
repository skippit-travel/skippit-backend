package com.skippit.email;

import com.skippit.common.Status;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/admin/email/events")
public class EmailEventRest {
    private final EmailTemplateService emailTemplateService;

    public EmailEventRest(EmailTemplateService emailTemplateService) {
        this.emailTemplateService = emailTemplateService;
    }

    @GetMapping
    public List<EmailEvent> get(@RequestParam(required = false) String filter) {
        List<EmailEvent> events;
        List<EmailEvent> eventsAll = Arrays.asList(EmailEvent.values());

        if ( "nonset".equals(filter) ) {
            List<EmailEvent> eventsInDb = emailTemplateService
                    .findAllByStatus(Status.ACTIVE)
                    .stream()
                    .map(EmailTemplate::getEvent)
                    .collect(Collectors.toList());

            events = eventsAll
                    .stream()
                    .filter(event -> !eventsInDb.contains(event))
                    .collect(Collectors.toList());
        }
        else {
            events = eventsAll;
        }

        return events;
    }
}
