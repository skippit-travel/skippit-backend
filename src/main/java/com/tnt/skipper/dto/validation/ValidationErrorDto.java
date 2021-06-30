package com.tnt.skipper.dto.validation;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author TnT
 */
@Data
public class ValidationErrorDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<ErrorDto> validationErrors;

    /**
     * Constructor
     *
     */
    public ValidationErrorDto() {}

    /**
     * Constructor
     *
     * @param validationErrors List of ErrorDto
     */
    public ValidationErrorDto(List<ErrorDto> validationErrors) {
        this.validationErrors = validationErrors;
    }

    /**
     * Add new error
     *
     * @param error ErrorDto
     */
    public void add(ErrorDto error) {
        if ( validationErrors == null ) {
            validationErrors = new ArrayList<>();
        }
        validationErrors.add(error);
    }

    /**
     * Add list of errors
     *
     * @param error List of ErrorDto
     */
    public void addAll(List<ErrorDto> error) {
        if ( validationErrors == null ) {
            validationErrors = new ArrayList<>();
        }
        validationErrors.addAll(error);
    }
}
