package com.skippit.service.newsletter;

import com.skippit.model.newsletter.Newsletter;
import com.skippit.repository.newsletter.NewsletterRepository;
import com.skippit.service.AbstractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author TnT
 */
@Service(NewsletterService.SPRING_KEY)
public class NewsletterService extends AbstractService<Newsletter, NewsletterRepository> {
	public static final String SPRING_KEY = "com.skippit.service.interested.InterestedForProductService";
	private final Logger logger = LoggerFactory.getLogger(NewsletterService.class);

	/**
	 * Constructor
	 *
	 * @param repo NewsletterService
	 */
	@Autowired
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
