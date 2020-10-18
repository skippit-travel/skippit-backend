package com.tnt.skipper.config.rest;

import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.service.message.ErrorMessageService;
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
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@ControllerAdvice
public class RestControllerValidationHandler {

    @Autowired
    private ErrorMessageService errorService;

    /**
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ValidationErrorDto processValidationError(MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();
        List<FieldError> errors = result.getFieldErrors();

        List<ErrorDto> errorDtos = errors
                .stream()
                .map(this::processFieldError)
                .collect(Collectors.toList());

        return new ValidationErrorDto(errorDtos);
    }

    /**
     *
     * @param error
     * @return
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
