package com.skippit.service.email;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmailFacadeTest {
    @Test
    void localEmailLinksKeepSchemeAndPort() {
        var delivery = mock(EmailService.class);
        var templates = mock(EmailTemplateService.class);
        var facade = new EmailFacade(delivery, templates);
        ReflectionTestUtils.setField(facade, "origin", "http://localhost:3000");
        ReflectionTestUtils.setField(facade, "noreply", "test@example.test");
        ReflectionTestUtils.setField(facade, "registerConfirmationPath", "/auth/verify");
        ReflectionTestUtils.setField(facade, "forgotPasswordChange", "/auth/forgot/change");
        ReflectionTestUtils.setField(facade, "newsLetterUnsubscribePath", "/newsletter/unsubscribe");
        facade.sendRegister("user@example.test", "Test", "verify-token");
        facade.sendForgotPassword("user@example.test", "Test", "reset-token");
        facade.sendNewsletterSubscribe("user@example.test", "unsubscribe-token");
        verify(delivery).send(anyString(), anyString(), isNull(), eq(Map.of(
                "name", "Test", "confirmationLink", "http://localhost:3000/auth/verify/verify-token")));
        verify(delivery).send(anyString(), anyString(), isNull(), eq(Map.of(
                "firstName", "Test", "changePasswordLink", "http://localhost:3000/auth/forgot/change?token=reset-token")));
        verify(delivery).send(anyString(), anyString(), isNull(), eq(Map.of(
                "unsubscribeLink", "http://localhost:3000/newsletter/unsubscribe?token=unsubscribe-token")));
    }
}
