package com.skippit.security.config;

import com.skippit.config.SkippitProperties;
import com.skippit.model.role.PermissionEnum;
import com.skippit.security.model.jwt.JWTConfigurer;
import com.skippit.security.model.jwt.TokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.util.CollectionUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);
    private final TokenProvider tokenProvider;
    private final SkippitProperties skippitProperties;

    /**
     * Constructor
     *
     * @param tokenProvider TokenProvider
     * @param skippitProperties SkippitProperties
     */
    public SecurityConfig(
            TokenProvider tokenProvider,
            SkippitProperties skippitProperties
    ) {
        this.tokenProvider = tokenProvider;
        this.skippitProperties = skippitProperties;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = skippitProperties.getSecurity().getCors();
        if (!CollectionUtils.isEmpty(config.getAllowedOriginPatterns())) {
            throw new IllegalStateException("skippit.security.cors.allowed-origin-patterns is not supported: list each exact frontend origin in allowed-origins");
        }
        if (!CollectionUtils.isEmpty(config.getAllowedOrigins())) {
            logger.debug("Registering CORS filter");
            source.registerCorsConfiguration("/api/**", config);
            source.registerCorsConfiguration("/authentication/**", config);
            source.registerCorsConfiguration("/oauth/**", config);
            source.registerCorsConfiguration("/management/**", config);
            source.registerCorsConfiguration("/v3/api-docs", config);
            source.registerCorsConfiguration("/swagger-ui/**", config);
        }
        return new CorsFilter(source);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .addFilterBefore(corsFilter(), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(authenticationRequestGuard(), UsernamePasswordAuthenticationFilter.class)
        .headers()
            .contentSecurityPolicy(skippitProperties.getSecurity().getContentSecurityPolicy())
        .and()
            .referrerPolicy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
        .and()
            .permissionsPolicy().policy("camera=(), fullscreen=(self), geolocation=(), gyroscope=(), magnetometer=(), microphone=(), midi=(), payment=(), sync-xhr=()")
        .and()
            .frameOptions().sameOrigin()
        .and()
            .anonymous()
        .and()
            .formLogin().disable()
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        .and()
            .authorizeHttpRequests(requests -> requests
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

                .requestMatchers("/api/newsletter/**").permitAll()
                .requestMatchers("/api/search/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/product/crew/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/product/yachts/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/media/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/commons/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/availability/**").permitAll()

                .requestMatchers("/api/admin/**").hasAuthority(PermissionEnum.ADMIN_AUTHORITY.name())
                .requestMatchers(HttpMethod.GET, "/api/users").hasAuthority(PermissionEnum.ADMIN_AUTHORITY.name())

                .requestMatchers("/chat/**").permitAll()
                .requestMatchers(EndpointRequest.to(HealthEndpoint.class)).permitAll()

                .anyRequest().authenticated()
            )
            .apply(securityConfigurerAdapter());
        return http.build();
    }

    private AuthenticationRequestGuard authenticationRequestGuard() {
        List<String> origins = skippitProperties.getSecurity().getCors().getAllowedOrigins();
        return new AuthenticationRequestGuard(origins == null ? List.of() : origins);
    }

    private JWTConfigurer securityConfigurerAdapter() {
        return new JWTConfigurer(tokenProvider);
    }
}
