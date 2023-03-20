package com.tnt.skipper.service.email;

import com.tnt.skipper.model.email.EmailTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.util.Locale;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
@Service(EmailService.SPRING_KEY)
public class EmailService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.email.EmailService";

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    /**
     * Constructor
     *
     * @param mailSender JavaMailSender
     * @param templateEngine TemplateEngine
     */
    @Autowired
    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    /**
     *
     * @param from Email from
     * @param to Emails to
     * @param subject Email subject
     * @param body Email body
     * @param params Email parameters
     */
    public void send(String from, String[] to, String subject, String body, Map<String, Object> params) {

        // Prepare the evaluation context
        final Context ctx = new Context(Locale.ENGLISH);
        params.forEach(ctx::setVariable);

        try {
            // Prepare message using a Spring helper
            final MimeMessage mimeMessage = this.mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, false, "UTF-8");
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);

            // Create the HTML body using Thymeleaf
            final String htmlContent = this.templateEngine.process(body, ctx);
            message.setText(htmlContent, true);

            // Send mail
            this.mailSender.send(mimeMessage);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     *
     * @param from Email from
     * @param to Email to
     * @param template Email template to be sent
     * @param params Email parameters
     */
    public void send(String from, String to, EmailTemplate template, Map<String, Object> params) {
        send(from, new String[] {to}, template.getSubject(null), template.getBody(null), params);
    }

    /**
     * Send email
     *
     * @param email The email to be sent
     */
    @Async
    public void send(SimpleMailMessage email) {
        mailSender.send(email);
    }
}