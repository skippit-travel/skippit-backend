package com.skippit.config.rest;

import com.skippit.dto.validation.ErrorDto;
import com.skippit.dto.validation.ValidationsDto;
import com.skippit.service.message.ErrorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@ControllerAdvice
public class RestControllerValidationHandler {

    private final ErrorService errorService;

    /**
     * Constructor
     *
     * @param errorService ErrorService
     */
    @Autowired
    public RestControllerValidationHandler(ErrorService errorService) {
        this.errorService = errorService;
    }

    /**
     * Handles validation errors stemming from method argument validation failures.
     *
     * @param ex MethodArgumentNotValidException
     * @return ValidationErrorDto
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ValidationsDto processValidationError(MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();
        List<FieldError> errors = result.getFieldErrors();

        List<ErrorDto> errorDtos = errors
                .stream()
                .map(this::processFieldError)
                .toList();

        return new ValidationsDto(errorDtos);
    }

    /**
     * Processes a given FieldError by extracting its default message as an error code
     * and retrieving the corresponding error message from the ErrorService.
     *
     * @param error FieldError - the FieldError object representing a validation error
     * @return ErrorDto
     */
    private ErrorDto processFieldError(FieldError error) {
        String code = null;
        String msg = null;
        if ( error != null ) {
            code = error.getDefaultMessage();
            msg = errorService.get(error.getDefaultMessage());
        }
        return new ErrorDto(code, msg);
    }
}
