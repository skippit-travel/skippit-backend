package com.tnt.skipper.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 *
 * @author TnT
 *
 */
@Configuration
@EnableJpaAuditing
public class SkippitConfig {

    @Primary
    @Bean(name = "messageSource")
    public ReloadableResourceBundleMessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageBundle = new ReloadableResourceBundleMessageSource();
        messageBundle.setBasename("classpath:messages/errors");
        messageBundle.setDefaultEncoding("UTF-8");
        return messageBundle;
    }
}
