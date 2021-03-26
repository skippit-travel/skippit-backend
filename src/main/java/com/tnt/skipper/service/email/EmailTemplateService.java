package com.tnt.skipper.service.email;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.model.email.EmailTemplate;
import com.tnt.skipper.repository.email.EmailTemplateRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author TnT
 */
@Service(EmailTemplateService.SPRING_KEY)
public class EmailTemplateService extends AbstractService<EmailTemplate, EmailTemplateRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.email.EmailTemplateService";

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
