package com.skippit.newsletter;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class NewsletterService extends AbstractService<Newsletter, NewsletterRepository> {
    private static final Duration CONFIRMATION_RESEND_INTERVAL = Duration.ofMinutes(15);

    public NewsletterService(NewsletterRepository repo) {
        super(repo);
    }

    @Transactional(readOnly = true)
    public List<NewsletterResponse> findAllResponses() {
        return repo.findAll()
                .stream()
                .map(NewsletterResponse::from)
                .toList();
    }

    public Newsletter findOneByEmail(String email) {
        return repo.findOneByEmail(email);
    }

    public Optional<Newsletter> findOneByUnsubscribeToken(String token) {
        return repo.findOneByUnsubscribeToken(token);
    }

    public void deleteByUnsubscribeToken(String token) {
        repo.deleteByUnsubscribeToken(token);
    }

    public boolean markConfirmationSent(Long id) {
        LocalDateTime now = LocalDateTime.now();
        return repo.markConfirmationSent(id, now, now.minus(CONFIRMATION_RESEND_INTERVAL)) > 0;
    }

    public void updateLocale(Long id, Locale locale) {
        repo.updateLocale(id, locale);
    }

    public boolean markConfirmed(Long id) {
        return repo.markConfirmed(id, LocalDateTime.now()) > 0;
    }
}
