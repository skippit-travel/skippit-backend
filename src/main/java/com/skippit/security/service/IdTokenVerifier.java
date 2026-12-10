package com.skippit.security.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class IdTokenVerifier {
    private static final Duration JWKS_TIMEOUT = Duration.ofSeconds(5);

    private final NimbusJwtDecoder decoder;

    public IdTokenVerifier(String jwksUri, Collection<String> issuers, Collection<String> audiences) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(JWKS_TIMEOUT);
        requestFactory.setReadTimeout(JWKS_TIMEOUT);
        decoder = NimbusJwtDecoder.withJwkSetUri(jwksUri).restOperations(new RestTemplate(requestFactory)).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(
                new JwtClaimValidator<Object>(JwtClaimNames.ISS, issuer -> issuers.contains(String.valueOf(issuer))),
                new JwtClaimValidator<List<String>>(JwtClaimNames.AUD, audience -> audience != null && audience.stream().anyMatch(audiences::contains))
        ));
    }

    public Optional<Jwt> verify(String idToken) {
        try {
            return Optional.of(decoder.decode(idToken));
        } catch (BadJwtException e) {
            return Optional.empty();
        } catch (JwtException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not check the ID token", e);
        }
    }

    public static boolean isTrue(Object claim) {
        return "true".equals(String.valueOf(claim));
    }
}
