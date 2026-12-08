package com.skippit.security.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class FacebookDto implements Serializable {
    private List<String> roles;
    private String fbAccessToken;
}
