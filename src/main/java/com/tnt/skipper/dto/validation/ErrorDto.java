package com.tnt.skipper.dto.validation;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
