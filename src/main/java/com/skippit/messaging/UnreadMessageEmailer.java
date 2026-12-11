package com.skippit.messaging;

import com.skippit.config.SkippitProperties;
import com.skippit.email.EmailFacade;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class UnreadMessageEmailer {
    private final MessagingService messagingService;
    private final EmailFacade emailFacade;
    private final Duration delay;

    public UnreadMessageEmailer(MessagingService messagingService, EmailFacade emailFacade, SkippitProperties skippitProperties) {
        this.messagingService = messagingService;
        this.emailFacade = emailFacade;
        this.delay = skippitProperties.getMessaging().getUnreadEmail().getDelay();
    }

    @Scheduled(fixedDelayString = "${skippit.messaging.unread-email.check-interval}")
    public void sendEmails() {
        messagingService.claimUnreadMessageEmails(delay)
                .forEach(email -> emailFacade.sendNewMessage(email.recipient(), email.senderName(), email.conversationId()));
    }
}
