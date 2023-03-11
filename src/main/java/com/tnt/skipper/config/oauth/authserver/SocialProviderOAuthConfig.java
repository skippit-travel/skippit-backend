//package com.tnt.skipper.config.oauth.authserver;
//
//import com.github.scribejava.apis.FacebookApi;
//import com.github.scribejava.apis.GoogleApi20;
//import com.github.scribejava.apis.TwitterApi;
//import com.github.scribejava.core.builder.ServiceBuilder;
//import com.github.scribejava.core.oauth.OAuth10aService;
//import com.github.scribejava.core.oauth.OAuth20Service;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.env.Environment;
//
///**
// * Social Login Configuration
// *
// * @author TnT
// */
//@Configuration
//public class SocialProviderOAuthConfig {
//
//    @Bean
//    @Qualifier(value = "FacebookService")
//    public OAuth20Service facebookService(Environment env) {
//        return new ServiceBuilder(env.getProperty("skippit.oauth2.provider.facebook.app-id"))
//                .apiSecret(env.getProperty("skippit.oauth2.provider.facebook.app-secret"))
//                .callback(env.getProperty("skippit.oauth2.provider.facebook.callback"))
//                .build(FacebookApi.instance());
//    }
//
//    @Bean
//    @Qualifier(value = "TwitterLoginService")
//    public OAuth10aService twitterLoginService(Environment env) {
//        return new ServiceBuilder(env.getProperty("skippit.oauth2.provider.twitter.consumer-key"))
//                .apiSecret(env.getProperty("skippit.oauth2.provider.twitter.consumer-secret"))
//                .callback(env.getProperty("skippit.oauth2.provider.twitter.login-callback"))
//                .build(TwitterApi.instance());
//    }
//
//    @Bean
//    @Qualifier(value = "TwitterLinkService")
//    public OAuth10aService twitterLinkService(Environment env) {
//        return new ServiceBuilder(env.getProperty("skippit.oauth2.provider.twitter.consumer-key"))
//                .apiSecret(env.getProperty("skippit.oauth2.provider.twitter.consumer-secret"))
//                .callback(env.getProperty("skippit.oauth2.provider.twitter.link-callback"))
//                .build(TwitterApi.instance());
//    }
//
//    @Bean
//    @Qualifier(value = "GoogleLoginService")
//    public OAuth20Service googleLoginService(Environment env) {
//        return new ServiceBuilder(env.getProperty("skippit.oauth2.provider.google.consumer-id"))
//                .apiSecret(env.getProperty("skippit.oauth2.provider.google.consumer-secret"))
//                .defaultScope("profile email")
//                .callback(env.getProperty("skippit.oauth2.provider.google.login-callback"))
//                .build(GoogleApi20.instance());
//    }
//
//    @Bean
//    @Qualifier(value = "GoogleLinkService")
//    public OAuth20Service googleLinkService(Environment env) {
//        return new ServiceBuilder(env.getProperty("skippit.oauth2.provider.google.consumer-id"))
//                .apiSecret(env.getProperty("skippit.oauth2.provider.google.consumer-secret"))
//                .defaultScope("profile email")
//                .callback(env.getProperty("skippit.oauth2.provider.google.link-callback"))
//                .build(GoogleApi20.instance());
//    }
//}