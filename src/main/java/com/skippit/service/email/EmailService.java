package com.skippit.service.email;

import com.skippit.model.email.EmailTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.util.Locale;
import java.util.Map;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public void send(String from, String[] to, String subject, String body, Map<String, Object> params) {
        final Context ctx = new Context(Locale.ENGLISH);
        params.forEach(ctx::setVariable);

        try {
            final MimeMessage mimeMessage = this.mailSender.createMimeMessage();
            final MimeMessageHelper message = new MimeMessageHelper(mimeMessage, false, "UTF-8");
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);

            final String htmlContent = this.templateEngine.process(body, ctx);
            message.setText(htmlContent, true);

            this.mailSender.send(mimeMessage);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void send(String from, String to, EmailTemplate template, Map<String, Object> params) {
        send(from, new String[] {to}, template.getSubject(null), template.getBody(null), params);
    }
}
