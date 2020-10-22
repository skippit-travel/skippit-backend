package com.tnt.skipper.service.email;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(EmailTemplateService.SPRING_KEY)
public class EmailTemplateService {

    public static final String SPRING_KEY = "com.tnt.skipper.service.email.EmailTemplateService";

    private Environment env;
    private EmailService emailService;

    /**
     * Constructor
     *
     * @param env
     * @param emailService
     */
    @Autowired
    public EmailTemplateService(Environment env, EmailService emailService) {
        this.env = env;
        this.emailService = emailService;
    }

    /**
     *
     * @param email
     * @param confirmToken
     */
    public void sendRegisterConfirmationEmail(String email, String confirmToken) {
        String confirmationURL = env.getProperty("skippit.oauth2.register.confirmation-link");
        String noreply = env.getProperty("skippit.email.noreply");

        String subject = "Registration Confirmation";
        StringBuilder body = new StringBuilder();
        body
                .append("To confirm your e-mail address, please click the link below:")
                .append("\n")
                .append(confirmationURL).append("/").append(confirmToken);

        // send confirmation email to new user
        SimpleMailMessage registrationEmail = new SimpleMailMessage();
        registrationEmail.setTo(email);
        registrationEmail.setSubject(subject);
        registrationEmail.setText(body.toString());
        registrationEmail.setFrom(noreply);

        // Send the email
        emailService.sendEmail(registrationEmail);
    }

    /**
     *
     * @param email
     * @param password
     */
    public void sendPasswordResetEmail(String email, String password) {
        String noreply = env.getProperty("skipper.email.noreply");

        // create password reset email
        SimpleMailMessage passwordResetEmail = new SimpleMailMessage();
        passwordResetEmail.setTo(email);
        passwordResetEmail.setSubject("Forgot Password");
        passwordResetEmail.setText("New Password: " + password);
        passwordResetEmail.setFrom(noreply);


        // Send the email
        emailService.sendEmail(passwordResetEmail);
    }

    /**
     *
     * @param email
     */
    public void sendPasswordChangedEmail(String email) {
        String noreply = env.getProperty("skipper.email.noreply");

        // create password changed email
        SimpleMailMessage passwordChangedEmail = new SimpleMailMessage();
        passwordChangedEmail.setTo(email);
        passwordChangedEmail.setSubject("Password changed");
        passwordChangedEmail.setText("You just changed your password");
        passwordChangedEmail.setFrom(noreply);

        // Send the email
        emailService.sendEmail(passwordChangedEmail);
    }
}
