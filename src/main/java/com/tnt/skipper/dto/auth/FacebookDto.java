package com.tnt.skipper.dto.auth;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author TnT
 */
@Data
public class FacebookDto implements Serializable {
    private List<String> roles;
    private String fbAccessToken;
}
