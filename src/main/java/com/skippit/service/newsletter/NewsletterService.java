package com.skippit.service.newsletter;

import com.skippit.model.newsletter.Newsletter;
import com.skippit.repository.newsletter.NewsletterRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class NewsletterService extends AbstractService<Newsletter, NewsletterRepository> {
    public NewsletterService(NewsletterRepository repo) {
        super(repo);
    }

    public Newsletter findOneByEmail(String email) {
        return getRepo().findOneByEmail(email);
    }

    public Optional<Newsletter> findOneByUnsubscribeToken(String token) {
        return getRepo().findOneByUnsubscribeToken(token);
    }

    public void deleteByUnsubscribeToken(String token) {
        getRepo().deleteByUnsubscribeToken(token);
    }
}
