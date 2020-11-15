package com.tnt.skipper.service.email;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(EmailService.SPRING_KEY)
public class EmailService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.email.EmailService";

    private final JavaMailSender mailSender;

    /**
     * Constructor
     *
     * @param mailSender JavaMailSender
     */
    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Send email
     *
     * @param email The email to be sent
     */
    @Async
    public void sendEmail(SimpleMailMessage email) {
        mailSender.send(email);
    }
}