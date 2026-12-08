package com.skippit.rest.newsletter;

import com.skippit.dto.newsletter.LaunchNewsletterDto;
import com.skippit.dto.newsletter.NewsletterDto;
import com.skippit.model.newsletter.Newsletter;
import com.skippit.model.newsletter.NewsletterType;
import com.skippit.service.email.EmailFacade;
import com.skippit.service.newsletter.NewsletterService;
import com.skippit.transform.TransformNewsletter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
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
    public ResponseEntity<List<NewsletterDto>> get() {
        List<NewsletterDto> newsletters = newsletterService.findAll()
                .stream()
                .map(TransformNewsletter::toDtoAdmin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(newsletters);
    }

    @PostMapping
    public ResponseEntity<Long> launchNewsletter(@RequestBody @Valid LaunchNewsletterDto dto) {
        logger.info("Subscribe to launch newsletter: {}", dto.getEmail());

        Newsletter newsletter = TransformNewsletter.fromDto(dto);
        newsletter.setType(NewsletterType.LAUNCH);
        if (newsletterService.findOneByEmail(newsletter.getEmail()) != null) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        newsletter = newsletterService.save(newsletter);

        emailFacade.sendNewsletterSubscribe(newsletter.getEmail(), newsletter.getUnsubscribeToken());

        return ResponseEntity.ok(newsletter.getId());
    }

    @DeleteMapping
    public ResponseEntity<Object> unsubscribe(@RequestParam String token) {
        Optional<Newsletter> newsletterOptional = newsletterService.findOneByUnsubscribeToken(token);

        newsletterOptional
            .ifPresent(newsletter -> {
                logger.info("Unsubscribe from newsletter: {}", newsletter.getEmail());

                newsletterService.deleteByUnsubscribeToken(newsletter.getUnsubscribeToken());
                emailFacade.sendNewsletterUnsubscribe(newsletter.getEmail());
            });

        if (newsletterOptional.isPresent()) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
