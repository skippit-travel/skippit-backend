package com.skippit.email;

import com.skippit.user.UserService;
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
    private final UserService userService;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine, UserService userService) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.userService = userService;
    }

    public void send(String from, String[] to, String subject, String body, Locale locale, Map<String, Object> params) {
        final Context ctx = new Context(locale != null ? locale : Locale.ENGLISH);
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
        send(from, to, findLocale(to), template, params);
    }

    public void send(String from, String to, Locale locale, EmailTemplate template, Map<String, Object> params) {
        send(from, new String[] {to}, template.getSubject(locale), template.getBody(locale), locale, params);
    }

    public Locale findLocale(String userEmail) {
        return userService.findLocaleByContactEmail(userEmail).orElse(Locale.ENGLISH);
    }
}
