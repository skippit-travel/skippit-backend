package com.tnt.skipper.config.oauth.resourceserver;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.lang.annotation.*;

@Target({ElementType.PARAMETER, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AuthenticationPrincipal(expression = "@currentUserService.getAuthUser(#this)")
public @interface CurrentUser {}