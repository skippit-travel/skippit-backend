package com.tnt.skipper.security.model.jwt;

import com.tnt.skipper.config.SkippitProperties;
import com.tnt.skipper.security.utils.AccessTokenUtils;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.AuthenticationConstants;
import com.tnt.skipper.security.service.SecurityMetersService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.stream.Collectors;

@Service
@DependsOn(JwtParserFactory.SPRING_KEY)
public class TokenProvider {
    private final Logger logger = LoggerFactory.getLogger(TokenProvider.class);
    private static final String INVALID_JWT_TOKEN = "Invalid JWT token.";
    private final Key signingKey;
    private final long jwtTokenValidityInSeconds;
    private final long refreshTokenValidityInSeconds;
    private final SecurityMetersService securityMetersService;

    /**
     * Constructor
     *
     * @param skippitProperties SkippitProperties
     * @param securityMetersService SecurityMetersService
     */
    public TokenProvider(SkippitProperties skippitProperties, SecurityMetersService securityMetersService) {
        signingKey = JwtParserFactory.getSigningKey();
        this.jwtTokenValidityInSeconds = 1000 * skippitProperties.getSecurity().getAuthentication().getJwt().getJwtTokenValidityInSeconds();
        this.refreshTokenValidityInSeconds = 1000 * skippitProperties.getSecurity().getAuthentication().getJwt().getRefreshTokenValidityInSeconds();
        this.securityMetersService = securityMetersService;
    }

    public String createToken(Authentication authentication, boolean isRefreshToken) {
        String authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        long now = (new Date()).getTime();
        Date validity;
        if (isRefreshToken) {
            validity = new Date(now + this.refreshTokenValidityInSeconds);
        } else {
            validity = new Date(now + this.jwtTokenValidityInSeconds);
        }

        return Jwts
                .builder()
                .setId(((AuthUser) authentication.getPrincipal()).getId().toString())
                .setSubject(authentication.getName())
                .claim(AuthenticationConstants.AUTHORITIES_KEY, authorities)
                .signWith(signingKey, SignatureAlgorithm.HS512)
                .setExpiration(validity)
                .compact();
    }

    public Authentication getAuthentication(String token) {
        Claims claims = AccessTokenUtils.getJwtParser().parseClaimsJws(token).getBody();

        Collection<? extends GrantedAuthority> authorities = Arrays
                .stream(claims.get(AuthenticationConstants.AUTHORITIES_KEY).toString().split(","))
                .filter(auth -> !auth.trim().isEmpty())
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        AuthUser principal = AuthUser.builder()
                .id(Long.valueOf(claims.getId()))
                .username(claims.getSubject())
                .password("")
                .authorities(authorities)
                .build();

        return new UsernamePasswordAuthenticationToken(principal, "", authorities);
    }

    public Authentication getAuthentication(Long id, String username, Collection<? extends GrantedAuthority> authorities) {
        AuthUser principal = AuthUser.builder()
                .id(id)
                .username(username)
                .password("")
                .authorities(authorities)
                .build();
        return new UsernamePasswordAuthenticationToken(principal, "", authorities);
    }

    public boolean validateToken(String authToken) {
        try {
            AccessTokenUtils.getJwtParser().parseClaimsJws(authToken);

            return true;
        } catch (ExpiredJwtException e) {
            this.securityMetersService.trackTokenExpired();

            logger.trace(INVALID_JWT_TOKEN, e);
        } catch (UnsupportedJwtException e) {
            this.securityMetersService.trackTokenUnsupported();

            logger.trace(INVALID_JWT_TOKEN, e);
        } catch (MalformedJwtException e) {
            this.securityMetersService.trackTokenMalformed();

            logger.trace(INVALID_JWT_TOKEN, e);
        } catch (SignatureException e) {
            this.securityMetersService.trackTokenInvalidSignature();

            logger.trace(INVALID_JWT_TOKEN, e);
        } catch (IllegalArgumentException e) { // TODO: should we let it bubble (no catch), to avoid defensive programming and follow the fail-fast principle?
            logger.error("Token validation error {}", e.getMessage());
        }

        return false;
    }
}

