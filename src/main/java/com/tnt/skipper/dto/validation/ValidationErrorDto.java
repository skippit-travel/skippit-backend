package com.tnt.skipper.dto.validation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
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
     * @param validationErrors
     */
    public ValidationErrorDto(List<ErrorDto> validationErrors) {
        this.validationErrors = validationErrors;
    }

    /**
     *
     * @param error
     */
    public void add(ErrorDto error) {
        if ( validationErrors == null ) {
            validationErrors = new ArrayList<>();
        }
        validationErrors.add(error);
    }

    public List<ErrorDto> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(List<ErrorDto> validationErrors) {
        this.validationErrors = validationErrors;
    }
}
