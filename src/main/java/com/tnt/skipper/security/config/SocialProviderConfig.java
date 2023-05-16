package com.tnt.skipper.security.config;

import com.github.scribejava.apis.FacebookApi;
import com.github.scribejava.apis.GoogleApi20;
import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.github.scribejava.core.oauth.OAuth20Service;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Social Login Configuration
 *
 * @author TnT
 */
@Configuration
public class SocialProviderConfig {

    @Bean
    @Qualifier(value = "FacebookService")
    public OAuth20Service facebookService(Environment env) {
        return new ServiceBuilder(env.getProperty("skippit.security.provider.facebook.app-id"))
                .apiSecret(env.getProperty("skippit.security.provider.facebook.app-secret"))
                .callback(env.getProperty("skippit.security.provider.facebook.callback"))
                .build(FacebookApi.instance());
    }

    @Bean
    @Qualifier(value = "TwitterLoginService")
    public OAuth10aService twitterLoginService(Environment env) {
        return new ServiceBuilder(env.getProperty("skippit.security.provider.twitter.consumer-key"))
                .apiSecret(env.getProperty("skippit.security.provider.twitter.consumer-secret"))
                .callback(env.getProperty("skippit.security.provider.twitter.login-callback"))
                .build(TwitterApi.instance());
    }

    @Bean
    @Qualifier(value = "TwitterLinkService")
    public OAuth10aService twitterLinkService(Environment env) {
        return new ServiceBuilder(env.getProperty("skippit.security.provider.twitter.consumer-key"))
                .apiSecret(env.getProperty("skippit.security.provider.twitter.consumer-secret"))
                .callback(env.getProperty("skippit.security.provider.twitter.link-callback"))
                .build(TwitterApi.instance());
    }

    @Bean
    @Qualifier(value = "GoogleLoginService")
    public OAuth20Service googleLoginService(Environment env) {
        return new ServiceBuilder(env.getProperty("skippit.security.provider.google.consumer-id"))
                .apiSecret(env.getProperty("skippit.security.provider.google.consumer-secret"))
                .defaultScope("profile email")
                .callback(env.getProperty("skippit.security.provider.google.login-callback"))
                .build(GoogleApi20.instance());
    }

    @Bean
    @Qualifier(value = "GoogleLinkService")
    public OAuth20Service googleLinkService(Environment env) {
        return new ServiceBuilder(env.getProperty("skippit.security.provider.google.consumer-id"))
                .apiSecret(env.getProperty("skippit.security.provider.google.consumer-secret"))
                .defaultScope("profile email")
                .callback(env.getProperty("skippit.security.provider.google.link-callback"))
                .build(GoogleApi20.instance());
    }
}