package com.skippit.dto.validation;

import com.skippit.dto.RestResponse;
import lombok.Data;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * @author TnT
 */
@Data
public class ValidationsDto implements RestResponse {
    @Serial private static final long serialVersionUID = 1L;

    private List<ErrorDto> errors;

    /**
     * Constructor
     */
    public ValidationsDto() {}

    /**
     * Constructor
     *
     * @param errors List of ErrorDto
     */
    public ValidationsDto(List<ErrorDto> errors) {
        this.errors = errors;
    }

    /**
     * Creates and returns a new instance of ValidationErrorDto.
     *
     * @return ValidationErrorDto
     */
    public static ValidationsDto create() {
        return new ValidationsDto();
    }

    /**
     * Add new error
     *
     * @param error ErrorDto
     */
    public ValidationsDto add(ErrorDto error) {
        if ( errors == null ) {
            errors = new ArrayList<>();
        }
        errors.add(error);
        return this;
    }

    /**
     * Add list of errors
     *
     * @param error List of ErrorDto
     */
    public void addAll(List<ErrorDto> error) {
        if ( errors == null ) {
            errors = new ArrayList<>();
        }
        errors.addAll(error);
    }

    /**
     * Checks if there are any errors present in the current instance.
     *
     * @return true if the errors list is not null and not empty; otherwise false
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }
}
