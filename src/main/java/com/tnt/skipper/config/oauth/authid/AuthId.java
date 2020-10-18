package com.tnt.skipper.config.oauth.authid;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AuthId {
	private Long id;
	private String name;
	private String username;
	private Boolean accountComplete;
}