package com.skippit.newsletter;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class NewsletterService extends AbstractService<Newsletter, NewsletterRepository> {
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
}
