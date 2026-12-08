package com.skippit.security.service;

import com.skippit.config.SkippitProperties;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.AuthenticationConstants;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.stream.Collectors;

@Service
public class AccessTokenProvider {
    private final JwtEncoder jwtEncoder;
    private final long jwtTokenValidityInSeconds;

    public AccessTokenProvider(JwtEncoder jwtEncoder, SkippitProperties skippitProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtTokenValidityInSeconds = skippitProperties.getSecurity().getAuthentication().getJwt().getJwtTokenValidityInSeconds();
    }

    public String createToken(AuthUser user) {
        String authorities = user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .id(user.getId().toString())
                .claim(AuthenticationConstants.AUTHORITIES_KEY, authorities)
                .expiresAt(Instant.now().plusSeconds(jwtTokenValidityInSeconds));
        if (user.getUsername() != null) {
            claims.subject(user.getUsername());
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS512).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}
