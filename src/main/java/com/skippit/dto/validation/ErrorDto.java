package com.skippit.dto.validation;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

public record ErrorDto(String code, String message) {}

/**
 *
 * @author TnT
 *
 */
//@Data
//@Builder
//public class ErrorDto implements Serializable {
//    @Serial
//    private static final long serialVersionUID = 1L;
//
//    private String code;
//    private String message;
//
//    /**
//     * Constructor
//     *
//     */
//    public ErrorDto() {}
//
//    /**
//     * Constructor
//     *
//     * @param code String
//     * @param message String
//     */
//    public ErrorDto(String code, String message) {
//        this.code = code;
//        this.message = message;
//    }
//}
