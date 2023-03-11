//package com.tnt.skipper.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.factory.PasswordEncoderFactories;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
///**
// *
// * @author TnT
// *
// */
////@EnableWebSecurity
//public class SkipperSecurityConfig extends WebSecurityConfigurerAdapter {
//
//    @Bean
//    @Override
//    public AuthenticationManager authenticationManagerBean() throws Exception {
//        return super.authenticationManagerBean();
//    }
//
//    @Override
//    protected void configure(HttpSecurity http) throws Exception {
//        http
//            .cors().and()
//            .csrf().disable()
//            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
//            .anonymous().and()
//            .authorizeRequests()
//                .antMatchers(HttpMethod.POST,"/oauth/facebook/**").permitAll()
//                .antMatchers(HttpMethod.POST,"/oauth/twitter/**").permitAll()
//                .antMatchers(HttpMethod.POST,"/oauth/google/**").permitAll()
//                .antMatchers(HttpMethod.POST, "/oauth/token/revoke").permitAll()
//                .antMatchers(HttpMethod.POST, "/oauth/register").permitAll()
//                .antMatchers(HttpMethod.PUT, "/oauth/confirm").permitAll()
//                .antMatchers(HttpMethod.POST, "/oauth/forgot").permitAll()
//                .antMatchers(HttpMethod.PUT, "/oauth/forgot").permitAll()
//
//                .antMatchers("/api/newsletter/**").permitAll()
//                .antMatchers("/api/search/**").permitAll()
//                .antMatchers(HttpMethod.GET, "/api/profiles/**").permitAll()
//                .antMatchers(HttpMethod.GET, "/api/media/**").permitAll()
//                .antMatchers(HttpMethod.GET, "/api/commons/**").permitAll()
//                .antMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
//                .antMatchers(HttpMethod.GET, "/api/availability/**").permitAll()
//                .anyRequest().authenticated();
////                .and()
////			.oauth2ResourceServer()
////				.jwt();
//    }
//
//    @Bean
//    public static PasswordEncoder passwordEncoder() {
//        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
//    }
//
////    @Bean
////    public FilterRegistrationBean corsFilter() {
////        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
////        CorsConfiguration config = new CorsConfiguration();
////        config.setAllowCredentials(true);
////        config.addAllowedOrigin("*");
////        config.addAllowedHeader("*");
////        config.addAllowedMethod("*");
////        source.registerCorsConfiguration("/**", config);
////        FilterRegistrationBean bean = new FilterRegistrationBean(new CorsFilter(source));
////        bean.setOrder(0);
////        return bean;
////    }
//}
