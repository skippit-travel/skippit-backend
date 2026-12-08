package com.skippit.security.utils;

import com.skippit.config.SkippitProperties;
import com.skippit.security.model.jwt.JwtParserFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class AccessTokenUtilsInitializer {
    private final SkippitProperties.Security.Authentication.Jwt.RefreshTokenCookie cookie;

    public AccessTokenUtilsInitializer(SkippitProperties skippitProperties) {
        this.cookie = skippitProperties.getSecurity().getAuthentication().getJwt().getRefreshTokenCookie();
    }

    @PostConstruct
    public void init() {
        AccessTokenUtils.setDomain(cookie.getDomain());
        AccessTokenUtils.setSecure(cookie.getSecure());
        AccessTokenUtils.setHttpOnly(cookie.getHttpOnly());
        AccessTokenUtils.setSameSite(cookie.getSameSite());
        AccessTokenUtils.setJwtParser(JwtParserFactory.get());
    }
}
