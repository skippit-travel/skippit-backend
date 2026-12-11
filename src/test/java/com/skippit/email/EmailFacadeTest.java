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
        facade.sendRegister("user@example.test", "Test", "verify-token");
        facade.sendForgotPassword("user@example.test", "Test", "reset-token");
        facade.sendNewsletterSubscribe("user@example.test", "unsubscribe-token", Locale.ENGLISH);
        verify(delivery).send(anyString(), anyString(), isNull(), eq(Map.of(
                "name", "Test", "confirmationLink", "http://localhost:3000/auth/verify/verify-token")));
        verify(delivery).send(anyString(), anyString(), isNull(), eq(Map.of(
                "firstName", "Test", "changePasswordLink", "http://localhost:3000/auth/forgot/change?token=reset-token")));
        verify(delivery).send(anyString(), anyString(), eq(Locale.ENGLISH), isNull(), eq(Map.of(
                "unsubscribeLink", "http://localhost:3000/newsletter/unsubscribe?token=unsubscribe-token")));
    }
}
