package com.skippit.security.utils;

import com.skippit.security.model.jwt.JwtParserFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class AccessTokenUtilsInitializer {
    @Value("${skippit.security.authentication.jwt.refresh-token-cookie.domain}")
    private String domain;

    @Value("${skippit.security.authentication.jwt.refresh-token-cookie.secure}")
    private Boolean secure;

    @Value("${skippit.security.authentication.jwt.refresh-token-cookie.http-only}")
    private Boolean httpOnly;

    @Value("${skippit.security.authentication.jwt.refresh-token-cookie.same-site:}")
    private String sameSite;

    @PostConstruct
    public void init() {
        AccessTokenUtils.setDomain(domain);
        AccessTokenUtils.setSecure(secure);
        AccessTokenUtils.setHttpOnly(httpOnly);
        AccessTokenUtils.setSameSite(sameSite);
        AccessTokenUtils.setJwtParser(JwtParserFactory.get());
    }
}
