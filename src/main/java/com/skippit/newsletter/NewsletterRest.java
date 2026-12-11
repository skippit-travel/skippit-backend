package com.skippit.newsletter;

import com.skippit.email.EmailFacade;
import com.skippit.security.model.RateLimit;
import com.skippit.security.service.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;

@RestController
@RequestMapping(value = "/api/newsletter")
public class NewsletterRest {
    private final Logger logger = LoggerFactory.getLogger(NewsletterRest.class);

    private final EmailFacade emailFacade;
    private final NewsletterService newsletterService;
    private final RateLimiter rateLimiter;

    public NewsletterRest(EmailFacade emailFacade, NewsletterService newsletterService, RateLimiter rateLimiter) {
        this.emailFacade = emailFacade;
        this.newsletterService = newsletterService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public Long launchNewsletter(@RequestBody @Valid LaunchNewsletterDto dto, HttpServletRequest request) {
        rateLimiter.checkAddress(RateLimit.NEWSLETTER_SIGN_UPS_PER_ADDRESS, request);
        logger.info("Subscribe to launch newsletter: {}", dto.getEmail());

        Newsletter newsletter = newsletterService.findOneByEmail(dto.getEmail());
        if (newsletter == null) {
            newsletter = TransformNewsletter.fromDto(dto);
            newsletter.setType(NewsletterType.LAUNCH);
        } else if (newsletter.getConfirmedAt() == null) {
            newsletter.setCrewTypes(dto.getCrewTypes());
        } else {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        newsletter = newsletterService.save(newsletter);

        emailFacade.sendNewsletterConfirm(newsletter.getEmail(), newsletter.getUnsubscribeToken());

        return newsletter.getId();
    }

    @PutMapping
    public void confirm(@RequestParam String token) {
        Newsletter newsletter = newsletterService.findOneByUnsubscribeToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (newsletter.getConfirmedAt() != null) return;
        logger.info("Confirm newsletter subscription: {}", newsletter.getEmail());

        newsletter.setConfirmedAt(LocalDateTime.now());
        newsletterService.save(newsletter);
        emailFacade.sendNewsletterSubscribe(newsletter.getEmail(), newsletter.getUnsubscribeToken());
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
