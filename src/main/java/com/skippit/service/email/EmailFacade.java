package com.skippit.service.email;

import com.skippit.model.email.EmailEvent;
import com.skippit.model.email.EmailTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class EmailFacade {
    private final EmailService emailService;
    private final EmailTemplateService emailTemplateService;

    @Value("${skippit.email.noreply}")
    private String noreply;

    @Value("${skippit.web.protocol}://${skippit.web.domain}")
    private String origin;

    @Value("${skippit.web.paths.verify-email}")
    private String registerConfirmationPath;

    @Value("${skippit.web.paths.forgot-password-change}")
    private String forgotPasswordChange;

    @Value("${skippit.web.paths.newsletter-unsubscribe}")
    private String newsLetterUnsubscribePath;

    public EmailFacade(EmailService emailService, EmailTemplateService emailTemplateService) {
        this.emailService = emailService;
        this.emailTemplateService = emailTemplateService;
    }

    public void sendRegister(String email, String name, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.REGISTER);

        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("confirmationLink", origin + registerConfirmationPath + "/" + token);

        emailService.send(noreply, email, template, params);
    }

    public void sendForgotPassword(String email, String firstName, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.PASSWORD_FORGOT);

        Map<String, Object> params = new HashMap<>();
        params.put("firstName", firstName);
        params.put("changePasswordLink", origin + forgotPasswordChange + "?token=" + token);
        emailService.send(noreply, email, template, params);
    }

    public void sendPasswordChanged(String email, String firstName) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.PASSWORD_CHANGE);

        Map<String, Object> params = new HashMap<>();
        params.put("firstName", firstName);
        emailService.send(noreply, email, template, params);
    }

    public void sendNewsletterSubscribe(String email, String unsubscribeToken) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_SUBSCRIBE);

        Map<String, Object> params = new HashMap<>();
        params.put("unsubscribeLink", origin + newsLetterUnsubscribePath + "?token=" + unsubscribeToken);
        emailService.send(noreply, email, template, params);
    }

    public void sendNewsletterUnsubscribe(String email) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_UNSUBSCRIBE);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, template, params);
    }

    public void sendBookingRequestUser(String email) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_USER);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, template, params);
    }

    public void sendBookingRequestBusiness(String email) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_BUSINESS);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, template, params);
    }

    public void sendBookingRequestApprove(String email) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_APPROVE);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, template, params);
    }

    public void sendBookingRequestReject(String email) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_REJECT);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, template, params);
    }

    public void sendBookingCanceled(String email) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_CANCELED);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, template, params);
    }
}
