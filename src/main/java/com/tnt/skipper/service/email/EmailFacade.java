package com.tnt.skipper.service.email;

import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.model.email.EmailTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
@Service(EmailFacade.SPRING_KEY)
public class EmailFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.email.EmailFacade";

    private final EmailService emailService;
    private final EmailTemplateService emailTemplateService;

    @Value("${skippit.email.noreply}")
    private String noreply;

    @Value("${skippit.web.domain}")
    private String domain;

    @Value("${skippit.web.paths.register-confirmation}")
    private String registerConfirmationLink;

    @Value("${skippit.web.paths.forgot-password-change}")
    private String forgotPasswordChange;

    /**
     * Constructor
     *
     * @param emailService EmailService
     * @param emailTemplateService EmailTemplateService
     */
    @Autowired
    public EmailFacade(EmailService emailService, EmailTemplateService emailTemplateService) {
        this.emailService = emailService;
        this.emailTemplateService = emailTemplateService;
    }

    /**
     * User registration email
     *
     * @param email User email
     * @param token Confirmation token
     */
    public void sendRegister(String email, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.REGISTER);

        Map<String, Object> params = new HashMap<>();
        params.put("confirmationLink", registerConfirmationLink + "/" + token);

        emailService.send(noreply, email, template, params);
    }

    //
    // OLD MECHANISM FROM HERE
    // TODO: Migrate to the EmailTemplate system and delete
    //

    /**
     * Register confirmation email
     *
     * @param email Whom to send the email
     * @param confirmToken Confirmation token
     */
    public void sendRegisterConfirmationEmail(String email, String confirmToken) {

        String subject = "Registration Confirmation";
        String body =
                "To confirm your e-mail address, please click the link below:\n" +
                domain + registerConfirmationLink + "/" + confirmToken;

        // send confirmation email to new user
        SimpleMailMessage registrationEmail = new SimpleMailMessage();
        registrationEmail.setTo(email);
        registrationEmail.setSubject(subject);
        registrationEmail.setText(body);
        registrationEmail.setFrom(noreply);

        // Send the email
        emailService.send(registrationEmail);
    }

    /**
     * Forgot password email
     *
     * @param email Whom to send the email
     * @param firstName First name
     * @param forgotPasswordToken Forgot password token
     */
    public void sendForgotPassword(String email, String firstName, String forgotPasswordToken) {

        String body =
                "Dear " + firstName + ",\n\n" +
                "You can change your password in the following link: \n" +
                domain + forgotPasswordChange + "?token=" + forgotPasswordToken + "\n\n" +
                "If you didn't initiate this process you can ignore this email.";

        SimpleMailMessage passwordChangedEmail = new SimpleMailMessage();
        passwordChangedEmail.setTo(email);
        passwordChangedEmail.setSubject("Forgot Password");
        passwordChangedEmail.setText(body);
        passwordChangedEmail.setFrom(noreply);
        emailService.send(passwordChangedEmail);
    }

    /**
     * Password changed email
     *
     * @param email Whom to send the email
     * @param firstName first name
     */
    public void sendPasswordChanged(String email, String firstName) {

        String body =
                "Dear " + firstName + ",\n\n" +
                "You have successfully changed your password!";

        SimpleMailMessage passwordChangedEmail = new SimpleMailMessage();
        passwordChangedEmail.setTo(email);
        passwordChangedEmail.setSubject("Password changed");
        passwordChangedEmail.setText(body);
        passwordChangedEmail.setFrom(noreply);
        emailService.send(passwordChangedEmail);
    }
}
