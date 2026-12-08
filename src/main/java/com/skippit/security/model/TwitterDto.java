package com.skippit.security.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class TwitterDto implements Serializable {
    private List<String> roles;
    private String token;
    private String tokenSecret;
    private String oauthToken;
    private String oauthVerifier;
}
