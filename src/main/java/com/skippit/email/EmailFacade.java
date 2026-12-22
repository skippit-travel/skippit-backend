package com.skippit.email;

import com.skippit.common.ActiveTimezones;
import com.skippit.config.SkippitProperties;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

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
    private final String tripsPath;
    private final String skipperListingPath;
    private final String businessSkipperListingPath;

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
        this.tripsPath = web.getPaths().getTrips();
        this.skipperListingPath = web.getPaths().getSkipperListing();
        this.businessSkipperListingPath = web.getPaths().getBusinessSkipperListing();
    }

    public void sendRegister(Recipient recipient, String name, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.REGISTER);

        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("confirmationLink", webUrl(recipient.locale()) + registerConfirmationPath + "/" + token);

        emailService.send(noreply, recipient, template, params);
    }

    public void sendForgotPassword(Recipient recipient, String firstName, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.PASSWORD_FORGOT);

        Map<String, Object> params = new HashMap<>();
        params.put("firstName", firstName);
        params.put("changePasswordLink", webUrl(recipient.locale()) + forgotPasswordChange + "?token=" + token);
        emailService.send(noreply, recipient, template, params);
    }

    public void sendPasswordChanged(Recipient recipient, String firstName) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.PASSWORD_CHANGE);

        Map<String, Object> params = new HashMap<>();
        params.put("firstName", firstName);
        emailService.send(noreply, recipient, template, params);
    }

    public void sendNewsletterConfirm(Recipient recipient, String token) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_CONFIRM);

        Map<String, Object> params = new HashMap<>();
        params.put("confirmationLink", webUrl(recipient.locale()) + newsletterConfirmPath + "?token=" + token);
        emailService.send(noreply, recipient, template, params);
    }

    public void sendNewsletterSubscribe(Recipient recipient, String unsubscribeToken) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_SUBSCRIBE);

        Map<String, Object> params = new HashMap<>();
        params.put("unsubscribeLink", webUrl(recipient.locale()) + newsLetterUnsubscribePath + "?token=" + unsubscribeToken);
        emailService.send(noreply, recipient, template, params);
    }

    public void sendNewsletterUnsubscribe(Recipient recipient) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEWSLETTER_UNSUBSCRIBE);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, recipient, template, params);
    }

    public void sendBookingRequestUser(Recipient recipient) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_USER);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, recipient, template, params);
    }

    public void sendBookingRequestBusiness(Recipient recipient) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_BUSINESS);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, recipient, template, params);
    }

    public void sendBookingRequestApprove(Recipient recipient) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_APPROVE);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, recipient, template, params);
    }

    public void sendBookingRequestReject(Recipient recipient) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REQUEST_REJECT);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, recipient, template, params);
    }

    public void sendBookingRequestExpired(Recipient recipient, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.BOOKING_REQUEST_EXPIRED, recipient, from, to);
    }

    public void sendInstantBookingUser(Recipient recipient, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.INSTANT_BOOKING_USER, recipient, from, to);
    }

    public void sendInstantBookingBusiness(Recipient recipient, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.INSTANT_BOOKING_BUSINESS, recipient, from, to);
    }

    public void sendInstantBookingExpired(Recipient recipient, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.INSTANT_BOOKING_EXPIRED, recipient, from, to);
    }

    public void sendBookingPaymentDue(Recipient recipient, Long bookingId, LocalDate from, LocalDate to, LocalDateTime dueAt) {
        Map<String, Object> params = bookingDates(recipient.locale(), from, to);
        params.put("dueTime", athensTime(recipient.locale(), dueAt));
        params.put("bookingLink", webUrl(recipient.locale()) + tripsPath + "/" + bookingId);
        emailService.send(noreply, recipient, emailTemplateService.findOneByEvent(EmailEvent.BOOKING_PAYMENT_DUE), params);
    }

    public void sendBookingPaymentDueBusiness(Recipient recipient, LocalDate from, LocalDate to, LocalDateTime dueAt) {
        Map<String, Object> params = bookingDates(recipient.locale(), from, to);
        params.put("dueTime", athensTime(recipient.locale(), dueAt));
        emailService.send(noreply, recipient, emailTemplateService.findOneByEvent(EmailEvent.BOOKING_PAYMENT_DUE_BUSINESS), params);
    }

    public void sendBookingPaidBusiness(Recipient recipient, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.BOOKING_PAID_BUSINESS, recipient, from, to);
    }

    public void sendBookingCanceledBusiness(Recipient recipient, LocalDate from, LocalDate to) {
        sendBookingDates(EmailEvent.BOOKING_CANCELED_BUSINESS, recipient, from, to);
    }

    public void sendBookingCanceled(Recipient recipient) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_CANCELED);

        Map<String, Object> params = new HashMap<>();
        emailService.send(noreply, recipient, template, params);
    }

    public void sendBookingRefunded(Recipient recipient, LocalDate from, LocalDate to, int amount) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_REFUNDED);

        Map<String, Object> params = bookingDates(recipient.locale(), from, to);
        params.put("amount", BigDecimal.valueOf(amount, 2));
        emailService.send(noreply, recipient, template, params);
    }

    public void sendBookingPaymentFailed(Recipient recipient, List<Long> bookingIds, LocalDate from, LocalDate to) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.BOOKING_PAYMENT_FAILED);

        Map<String, Object> params = bookingDates(recipient.locale(), from, to);
        params.put("bookings", bookingIds.stream().map(String::valueOf).collect(Collectors.joining(", ")));
        emailService.send(noreply, recipient, template, params);
    }

    public void sendListingRejected(Recipient recipient, Long skipperId, String reason) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.LISTING_REJECTED);

        Map<String, Object> params = new HashMap<>();
        params.put("reason", reason);
        params.put("listingLink", webUrl(recipient.locale()) + skipperListingPath + "/" + skipperId + "/personal");
        emailService.send(noreply, recipient, template, params);
    }

    public void sendListingApproved(Recipient recipient, Long skipperId) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.LISTING_APPROVED);

        Map<String, Object> params = new HashMap<>();
        params.put("listingLink", webUrl(recipient.locale()) + businessSkipperListingPath + "/" + skipperId);
        emailService.send(noreply, recipient, template, params);
    }

    public void sendNewMessage(Recipient recipient, String senderName, Long conversationId) {
        EmailTemplate template = emailTemplateService.findOneByEvent(EmailEvent.NEW_MESSAGE);

        Map<String, Object> params = new HashMap<>();
        params.put("senderName", senderName);
        params.put("conversationLink", webUrl(recipient.locale()) + messagesPath + "/" + conversationId);
        emailService.send(noreply, recipient, template, params);
    }

    private void sendBookingDates(EmailEvent event, Recipient recipient, LocalDate from, LocalDate to) {
        EmailTemplate template = emailTemplateService.findOneByEvent(event);
        emailService.send(noreply, recipient, template, bookingDates(recipient.locale(), from, to));
    }

    private Map<String, Object> bookingDates(Locale locale, LocalDate from, LocalDate to) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale);
        Map<String, Object> params = new HashMap<>();
        params.put("from", from);
        params.put("to", to);
        params.put("fromDate", formatter.format(from));
        params.put("toDate", formatter.format(to));
        return params;
    }

    private static String athensTime(Locale locale, LocalDateTime moment) {
        return DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", locale)
                .format(moment.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneId.of(ActiveTimezones.EUROPE_ATHENS)));
    }

    private String webUrl(Locale locale) {
        return GREEK.equals(locale) ? origin + "/el" : origin;
    }
}
