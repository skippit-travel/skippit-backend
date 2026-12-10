package com.skippit.push;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("skippit.push.expo")
public record ExpoPushProperties(String url, String accessToken) {
}
