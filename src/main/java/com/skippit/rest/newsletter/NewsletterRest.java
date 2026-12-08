package com.skippit.rest.newsletter;

import com.skippit.dto.newsletter.LaunchNewsletterDto;
import com.skippit.dto.newsletter.NewsletterResponse;
import com.skippit.model.newsletter.Newsletter;
import com.skippit.model.newsletter.NewsletterType;
import com.skippit.service.email.EmailFacade;
import com.skippit.service.newsletter.NewsletterService;
import com.skippit.transform.TransformNewsletter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/newsletter")
public class NewsletterRest {
    private final Logger logger = LoggerFactory.getLogger(NewsletterRest.class);

    private final EmailFacade emailFacade;
    private final NewsletterService newsletterService;

    public NewsletterRest(EmailFacade emailFacade, NewsletterService newsletterService) {
        this.emailFacade = emailFacade;
        this.newsletterService = newsletterService;
    }

    @GetMapping
    public List<NewsletterResponse> get() {
        return newsletterService.findAll()
                .stream()
                .map(NewsletterResponse::from)
                .collect(Collectors.toList());
    }

    @PostMapping
    public Long launchNewsletter(@RequestBody @Valid LaunchNewsletterDto dto) {
        logger.info("Subscribe to launch newsletter: {}", dto.getEmail());

        Newsletter newsletter = TransformNewsletter.fromDto(dto);
        newsletter.setType(NewsletterType.LAUNCH);
        if (newsletterService.findOneByEmail(newsletter.getEmail()) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        newsletter = newsletterService.save(newsletter);

        emailFacade.sendNewsletterSubscribe(newsletter.getEmail(), newsletter.getUnsubscribeToken());

        return newsletter.getId();
    }

    @DeleteMapping
    public void unsubscribe(@RequestParam String token) {
        Newsletter newsletter = newsletterService.findOneByUnsubscribeToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        logger.info("Unsubscribe from newsletter: {}", newsletter.getEmail());

        newsletterService.deleteByUnsubscribeToken(newsletter.getUnsubscribeToken());
        emailFacade.sendNewsletterUnsubscribe(newsletter.getEmail());
    }
}
