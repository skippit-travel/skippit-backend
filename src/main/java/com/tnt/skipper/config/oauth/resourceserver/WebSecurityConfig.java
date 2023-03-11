//package com.tnt.skipper.config.oauth.resourceserver;
//
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
//import org.springframework.security.config.http.SessionCreationPolicy;
//
//@EnableWebSecurity
//public class WebSecurityConfig extends WebSecurityConfigurerAdapter {
//
//	@Override
//	protected void configure(HttpSecurity http) throws Exception {
//		http
//				.cors().and()
//				.csrf().disable()
//				.anonymous().and()
//				.formLogin().disable()
//				.sessionManagement()
//				.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//			.and()
//				.authorizeRequests()
//				.antMatchers(HttpMethod.POST,"/oauth/facebook/**").permitAll()
//				.antMatchers(HttpMethod.POST,"/oauth/twitter/**").permitAll()
//				.antMatchers(HttpMethod.POST,"/oauth/google/**").permitAll()
//				.antMatchers(HttpMethod.POST, "/oauth/token/revoke").permitAll()
//				.antMatchers(HttpMethod.POST, "/oauth/register").permitAll()
//				.antMatchers(HttpMethod.PUT, "/oauth/confirm").permitAll()
//				.antMatchers(HttpMethod.POST, "/oauth/forgot").permitAll()
//				.antMatchers(HttpMethod.PUT, "/oauth/forgot").permitAll()
//
//				.antMatchers("/api/newsletter/**").permitAll()
//				.antMatchers("/api/search/**").permitAll()
//				.antMatchers(HttpMethod.GET, "/api/profiles/**").permitAll()
//				.antMatchers(HttpMethod.GET, "/api/media/**").permitAll()
//				.antMatchers(HttpMethod.GET, "/api/commons/**").permitAll()
//				.antMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
//				.antMatchers(HttpMethod.GET, "/api/availability/**").permitAll()
//
//				.anyRequest().authenticated()
//			.and()
//				.oauth2ResourceServer()
//				.jwt();
//	}
//}