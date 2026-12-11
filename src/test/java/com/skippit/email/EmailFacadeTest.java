package com.skippit.email;

import com.skippit.config.SkippitProperties;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmailFacadeTest {
    @Test
    void localEmailLinksKeepSchemeAndPort() {
        var delivery = mock(EmailService.class);
        var templates = mock(EmailTemplateService.class);
        var properties = new SkippitProperties();
        properties.getWeb().setProtocol("http");
        properties.getWeb().setDomain("localhost:3000");
        properties.getEmail().setNoreply("test@example.test");
        properties.getWeb().getPaths().setVerifyEmail("/auth/verify");
        properties.getWeb().getPaths().setForgotPasswordChange("/auth/forgot/change");
        properties.getWeb().getPaths().setNewsletterUnsubscribe("/newsletter/unsubscribe");
        var facade = new EmailFacade(delivery, templates, properties);
        var recipient = new Recipient("user@example.test", Locale.ENGLISH);
        facade.sendRegister(recipient, "Test", "verify-token");
        facade.sendForgotPassword(recipient, "Test", "reset-token");
        facade.sendNewsletterSubscribe(recipient, "unsubscribe-token");
        verify(delivery).send(anyString(), eq(recipient), isNull(), eq(Map.of(
                "name", "Test", "confirmationLink", "http://localhost:3000/auth/verify/verify-token")));
        verify(delivery).send(anyString(), eq(recipient), isNull(), eq(Map.of(
                "firstName", "Test", "changePasswordLink", "http://localhost:3000/auth/forgot/change?token=reset-token")));
        verify(delivery).send(anyString(), eq(recipient), isNull(), eq(Map.of(
                "unsubscribeLink", "http://localhost:3000/newsletter/unsubscribe?token=unsubscribe-token")));
    }
}
