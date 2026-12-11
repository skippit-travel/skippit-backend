package com.skippit.email;

import com.skippit.config.SkippitProperties;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class EmailFacade {
    private static final Locale GREEK = Locale.of("el");

    private final EmailService emailService;
    private final EmailTemplateService emailTemplateService;
    private final String noreply;
    private final String origin;
    private final String registerConfirmationPath;
    private final String forgotPasswordChange;
    private final String newsletterConfirmPath;
    private final String newsLetterUnsubscribePath;
    private final String messagesPath;

    public EmailFacade(EmailService emailService, EmailTemplateService emailTemplateService,
                       SkippitProperties skippitProperties) {
        this.emailService = emailService;
        this.emailTemplateService = emailTemplateService;
        var web = skippitProperties.getWeb();
        this.noreply = skippitProperties.getEmail().getNoreply();
        this.origin = web.getProtocol() + "://" + web.getDomain();
        this.registerConfirmationPath = web.getPaths().getVerifyEmail();
        this.forgotPasswordChange = web.getPaths().getForgotPasswordChange();
        this.newsletterConfirmPath = web.getPaths().getNewsletterConfirm();
        this.newsLetterUnsubscribePath = web.getPaths().getNewsletterUnsubscribe();
        this.messagesPath = web.getPaths().getMessages();
    }

    public void sendRegister(String email, String name, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.REGISTER);

        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("confirmationLink", webUrl(emailService.findLocale(email)) + registerConfirmationPath + "/" + token);

        emailService.send(noreply, email, template, params);
    }

    public void sendForgotPassword(String email, String firstName, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.PASSWORD_FORGOT);

        Map<String, Object> params = new HashMap<>();
        params.put("firstName", firstName);
        params.put("changePasswordLink", webUrl(emailService.findLocale(email)) + forgotPasswordChange + "?token=" + token);
        emailService.send(noreply, email, template, params);
    }

    public void sendPasswordChanged(String email, String firstName) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.PASSWORD_CHANGE);

        Map<String, Object> params = new HashMap<>();
        params.put("firstName", firstName);
        emailService.send(noreply, email, template, params);
    }

    public void sendNewsletterConfirm(String email, String token, Locale locale) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_CONFIRM);

        Map<String, Object> params = new HashMap<>();
        params.put("confirmationLink", webUrl(locale) + newsletterConfirmPath + "?token=" + token);
        emailService.send(noreply, email, locale, template, params);
    }

    public void sendNewsletterSubscribe(String email, String unsubscribeToken, Locale locale) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_SUBSCRIBE);

        Map<String, Object> params = new HashMap<>();
        params.put("unsubscribeLink", webUrl(locale) + newsLetterUnsubscribePath + "?token=" + unsubscribeToken);
        emailService.send(noreply, email, locale, template, params);
    }

    public void sendNewsletterUnsubscribe(String email, Locale locale) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_UNSUBSCRIBE);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, locale, template, params);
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

    public void sendBookingRequestExpired(String email, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.BOOKING_REQUEST_EXPIRED, email, from, to);
    }

    public void sendInstantBookingUser(String email, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.INSTANT_BOOKING_USER, email, from, to);
    }

    public void sendInstantBookingBusiness(String email, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.INSTANT_BOOKING_BUSINESS, email, from, to);
    }

    public void sendInstantBookingExpired(String email, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.INSTANT_BOOKING_EXPIRED, email, from, to);
    }

    public void sendBookingCanceledBusiness(String email, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.BOOKING_CANCELED_BUSINESS, email, from, to);
    }

    public void sendBookingCanceled(String email) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_CANCELED);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, email, template, params);
    }

    public void sendBookingRefunded(String email, LocalDate from, LocalDate to, int amount) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REFUNDED);

        Map<String, Object> params = new HashMap<>();
        params.put("from", from);
        params.put("to", to);
        params.put("amount", BigDecimal.valueOf(amount, 2));
        emailService.send(noreply, email, template, params);
    }

    public void sendNewMessage(String email, String senderName, Long conversationId) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEW_MESSAGE);

        Map<String, Object> params = new HashMap<>();
        params.put("senderName", senderName);
        params.put("conversationLink", webUrl(emailService.findLocale(email)) + messagesPath + "/" + conversationId);
        emailService.send(noreply, email, template, params);
    }

    private void sendBookingDates(EmailEvent event, String email, LocalDate from, LocalDate to) {
        EmailTemplate template = emailTemplateService.findOneByEvent(event);
        Locale locale = emailService.findLocale(email);

        Map<String, Object> params = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale);
        params.put("from", from);
        params.put("to", to);
        params.put("fromDate", formatter.format(from));
        params.put("toDate", formatter.format(to));
        emailService.send(noreply, email, locale, template, params);
    }

    private String webUrl(Locale locale) {
        return GREEK.equals(locale) ? origin + "/el" : origin;
    }
}
