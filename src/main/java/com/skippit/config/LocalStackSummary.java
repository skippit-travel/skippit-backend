package com.skippit.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty("LOCAL_STACK_SUMMARY")
public class LocalStackSummary {
    private static final Logger logger = LoggerFactory.getLogger(LocalStackSummary.class);

    public LocalStackSummary(@Value("${LOCAL_STACK_SUMMARY}") String summary) {
        logger.info(summary);
    }
}
