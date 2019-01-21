package com.tnt.skipper.dto.validation;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TnT
 *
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
}
