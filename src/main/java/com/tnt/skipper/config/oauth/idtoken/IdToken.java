package com.tnt.skipper.config.oauth.idtoken;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class IdToken {
	private Long id;
	private String name;
	private String username;
	private Boolean accountComplete;
}