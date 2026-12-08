package com.skippit.security.config;

import com.github.scribejava.apis.FacebookApi;
import com.github.scribejava.apis.GoogleApi20;
import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.skippit.config.SkippitProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SocialProviderConfig {
    private final SkippitProperties.Security.Provider provider;

    public SocialProviderConfig(SkippitProperties skippitProperties) {
        this.provider = skippitProperties.getSecurity().getProvider();
    }

    @Bean
    @Qualifier(value = "FacebookService")
    public OAuth20Service facebookService() {
        var facebook = provider.getFacebook();
        return new ServiceBuilder(facebook.getAppId())
                .apiSecret(facebook.getAppSecret())
                .callback(facebook.getCallback())
                .build(FacebookApi.instance());
    }

    @Bean
    @Qualifier(value = "TwitterLoginService")
    public OAuth10aService twitterLoginService() {
        var twitter = provider.getTwitter();
        return new ServiceBuilder(twitter.getConsumerKey())
                .apiSecret(twitter.getConsumerSecret())
                .callback(twitter.getLoginCallback())
                .build(TwitterApi.instance());
    }

    @Bean
    @Qualifier(value = "TwitterLinkService")
    public OAuth10aService twitterLinkService() {
        var twitter = provider.getTwitter();
        return new ServiceBuilder(twitter.getConsumerKey())
                .apiSecret(twitter.getConsumerSecret())
                .callback(twitter.getLinkCallback())
                .build(TwitterApi.instance());
    }

    @Bean
    @Qualifier(value = "GoogleLoginService")
    public OAuth20Service googleLoginService() {
        var google = provider.getGoogle();
        return new ServiceBuilder(google.getConsumerId())
                .apiSecret(google.getConsumerSecret())
                .defaultScope("profile email")
                .callback(google.getLoginCallback())
                .build(GoogleApi20.instance());
    }

    @Bean
    @Qualifier(value = "GoogleLinkService")
    public OAuth20Service googleLinkService() {
        var google = provider.getGoogle();
        return new ServiceBuilder(google.getConsumerId())
                .apiSecret(google.getConsumerSecret())
                .defaultScope("profile email")
                .callback(google.getLinkCallback())
                .build(GoogleApi20.instance());
    }
}
