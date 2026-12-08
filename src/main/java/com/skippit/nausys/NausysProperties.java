package com.skippit.nausys;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("nausys")
public record NausysProperties(String username, String password) {
}
