package com.skippit.newsletter;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/newsletter")
public class AdminNewsletterRest {
    private final NewsletterService newsletterService;

    public AdminNewsletterRest(NewsletterService newsletterService) {
        this.newsletterService = newsletterService;
    }

    @GetMapping
    public List<NewsletterResponse> get() {
        return newsletterService.findAllResponses();
    }
}
