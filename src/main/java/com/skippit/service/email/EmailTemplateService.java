package com.skippit.service.email;

import com.skippit.model.base.Status;
import com.skippit.model.email.EmailEvent;
import com.skippit.model.email.EmailTemplate;
import com.skippit.repository.email.EmailTemplateRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author TnT
 */
@Service(EmailTemplateService.SPRING_KEY)
public class EmailTemplateService extends AbstractService<EmailTemplate, EmailTemplateRepository> {
	public static final String SPRING_KEY = "com.skippit.service.email.EmailTemplateService";

	/**
	 * Constructor
	 *
	 * @param repo EmailTemplateRepository
	 */
	@Autowired
	public EmailTemplateService(EmailTemplateRepository repo) {
		super(repo);
	}

	/**
	 *
	 * @param event EmailEvent by which to look for email template
	 * @return The found email template
	 */
	public EmailTemplate findOneByEvent(EmailEvent event) {
		return getRepo().findOneByStatusAndEvent(Status.ACTIVE, event);
	}
}
