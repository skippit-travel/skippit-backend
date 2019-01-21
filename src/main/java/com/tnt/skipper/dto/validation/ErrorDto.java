package com.tnt.skipper.dto.validation;

import lombok.Data;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
public class ErrorDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private String message;

    /**
     * Constructor
     *
     */
    public ErrorDto() {}

    /**
     * Constructor
     *
     * @param code
     * @param message
     */
    public ErrorDto(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
