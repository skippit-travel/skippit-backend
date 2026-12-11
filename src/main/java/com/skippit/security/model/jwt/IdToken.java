package com.skippit.security.model.jwt;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class IdToken {
    @NotNull
    private Long id;
    private String name;
    private String username;
    private Boolean accountComplete;
}
