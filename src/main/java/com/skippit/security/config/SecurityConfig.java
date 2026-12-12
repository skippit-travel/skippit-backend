package com.skippit.security.config;

import com.skippit.config.SkippitProperties;
import com.skippit.security.utils.AuthenticationConstants;
import com.skippit.user.PermissionEnum;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);
    private final SkippitProperties skippitProperties;

    public SecurityConfig(SkippitProperties skippitProperties) {
        this.skippitProperties = skippitProperties;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(jwtSigningKey()).macAlgorithm(MacAlgorithm.HS512).build();
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSigningKey()));
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName(AuthenticationConstants.AUTHORITIES_KEY);
        authorities.setAuthoritiesClaimDelimiter(",");
        authorities.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        SkippitProperties.Security.Cors cors = skippitProperties.getSecurity().getCors();
        if (!CollectionUtils.isEmpty(cors.getAllowedOriginPatterns())) {
            throw new IllegalStateException("skippit.security.cors.allowed-origin-patterns is not supported: list each exact frontend origin in allowed-origins");
        }
        CorsConfiguration config = new CorsConfiguration(cors);
        if (cors.isAllowAnyLocalhostPort()) {
            config.addAllowedOriginPattern(SkippitProperties.Security.Cors.ANY_LOCALHOST_PORT);
        }
        if (!CollectionUtils.isEmpty(config.getAllowedOrigins()) || !CollectionUtils.isEmpty(config.getAllowedOriginPatterns())) {
            logger.debug("Registering CORS filter");
            source.registerCorsConfiguration("/api/**", config);
            source.registerCorsConfiguration("/authentication/**", config);
        }
        return new CorsFilter(source);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthenticationProvider jwtAuthenticationProvider = new JwtAuthenticationProvider(jwtDecoder());
        jwtAuthenticationProvider.setJwtAuthenticationConverter(jwtAuthenticationConverter());
        http
            .csrf(AbstractHttpConfigurer::disable)
            .addFilterBefore(corsFilter(), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(authenticationRequestGuard(), UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(skippitProperties.getSecurity().getContentSecurityPolicy()))
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicyHeader(permissions -> permissions.policy("camera=(), fullscreen=(self), geolocation=(), gyroscope=(), magnetometer=(), microphone=(), midi=(), payment=(), sync-xhr=()"))
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
            )
            .anonymous(Customizer.withDefaults())
            .formLogin(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requests -> requests
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.POST, "/authentication/token").permitAll()
                .requestMatchers(HttpMethod.POST, "/authentication/refresh").permitAll()
                .requestMatchers(HttpMethod.POST, "/authentication/revoke").permitAll()
                .requestMatchers(HttpMethod.POST, "/authentication/register").permitAll()
                .requestMatchers(HttpMethod.PUT, "/authentication/confirm").permitAll()
                .requestMatchers(HttpMethod.POST, "/authentication/forgot").permitAll()
                .requestMatchers(HttpMethod.PUT, "/authentication/forgot").permitAll()
                .requestMatchers(HttpMethod.POST,"/authentication/facebook/**").permitAll()
                .requestMatchers(HttpMethod.POST,"/authentication/twitter/**").permitAll()
                .requestMatchers(HttpMethod.POST,"/authentication/google/**").permitAll()
                .requestMatchers(HttpMethod.POST,"/authentication/apple/**").permitAll()

                .requestMatchers(HttpMethod.POST, "/api/newsletter").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/newsletter").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/newsletter").permitAll()
                .requestMatchers("/api/search/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/product/crew/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/product/yachts/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/media/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/commons/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/places", "/api/places/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/availability/**").permitAll()

                .requestMatchers("/api/admin/**").hasAuthority(PermissionEnum.ADMIN_AUTHORITY.name())
                .requestMatchers(HttpMethod.GET, "/api/users").hasAuthority(PermissionEnum.ADMIN_AUTHORITY.name())

                .requestMatchers("/chat/**").permitAll()
                .requestMatchers(EndpointRequest.to(HealthEndpoint.class)).permitAll()

                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(resourceServer -> resourceServer
                .authenticationManagerResolver(request -> bearerToken -> {
                    try {
                        return jwtAuthenticationProvider.authenticate(bearerToken);
                    } catch (AuthenticationException e) {
                        // An invalid token leaves the request anonymous: public routes still answer and protected ones return 403
                        return null;
                    }
                })
                .authenticationEntryPoint(new Http403ForbiddenEntryPoint())
                .accessDeniedHandler(new AccessDeniedHandlerImpl())
            );
        return http.build();
    }

    private AuthenticationRequestGuard authenticationRequestGuard() {
        SkippitProperties.Security.Cors cors = skippitProperties.getSecurity().getCors();
        List<String> origins = cors.getAllowedOrigins();
        return new AuthenticationRequestGuard(origins == null ? List.of() : origins, cors.isAllowAnyLocalhostPort());
    }

    private SecretKey jwtSigningKey() {
        String base64Secret = skippitProperties.getSecurity().getAuthentication().getJwt().getBase64Secret();
        if (ObjectUtils.isEmpty(base64Secret)) {
            throw new IllegalStateException("No base 64 secret has been set. Check property base64-secret");
        }
        return new SecretKeySpec(Base64.getMimeDecoder().decode(base64Secret), "HmacSHA512");
    }
}
