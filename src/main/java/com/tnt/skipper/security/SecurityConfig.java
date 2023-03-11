package com.tnt.skipper.security;

import com.tnt.skipper.config.SkippitProperties;
import com.tnt.skipper.security.jwt.JWTConfigurer;
import com.tnt.skipper.security.jwt.TokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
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

@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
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
        if (!CollectionUtils.isEmpty(config.getAllowedOrigins())) {
            logger.debug("Registering CORS filter");
            source.registerCorsConfiguration("/api/**", config);
            source.registerCorsConfiguration("/management/**", config);
            source.registerCorsConfiguration("/v3/api-docs", config);
            source.registerCorsConfiguration("/swagger-ui/**", config);
        }
        return new CorsFilter(source);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .addFilterBefore(corsFilter(), UsernamePasswordAuthenticationFilter.class)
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
            .authorizeRequests()
            .antMatchers(HttpMethod.POST, "/authentication/token").permitAll()
            .antMatchers(HttpMethod.POST, "/authentication/refresh").permitAll()
            .antMatchers(HttpMethod.POST, "/authentication/revoke").permitAll()
            .antMatchers(HttpMethod.POST, "/authentication/register").permitAll()
            .antMatchers(HttpMethod.PUT, "/authentication/confirm").permitAll()
            .antMatchers(HttpMethod.POST, "/authentication/forgot").permitAll()
            .antMatchers(HttpMethod.PUT, "/authentication/forgot").permitAll()
            .antMatchers(HttpMethod.POST,"/authentication/facebook/**").permitAll()
            .antMatchers(HttpMethod.POST,"/authentication/twitter/**").permitAll()
            .antMatchers(HttpMethod.POST,"/authentication/google/**").permitAll()

            .antMatchers("/api/newsletter/**").permitAll()
            .antMatchers("/api/search/**").permitAll()
            .antMatchers(HttpMethod.GET, "/api/profiles/**").permitAll()
            .antMatchers(HttpMethod.GET, "/api/media/**").permitAll()
            .antMatchers(HttpMethod.GET, "/api/commons/**").permitAll()
            .antMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
            .antMatchers(HttpMethod.GET, "/api/availability/**").permitAll()

            .anyRequest().authenticated()
        .and()
            .apply(securityConfigurerAdapter());
        return http.build();
    }

    private JWTConfigurer securityConfigurerAdapter() {
        return new JWTConfigurer(tokenProvider);
    }
}
