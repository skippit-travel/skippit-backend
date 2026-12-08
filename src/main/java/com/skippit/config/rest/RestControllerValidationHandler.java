package com.skippit.config.rest;

import com.skippit.dto.validation.ErrorDto;
import com.skippit.dto.validation.ValidationsDto;
import com.skippit.service.message.ErrorService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.IOException;
import java.util.List;

@ControllerAdvice
public class RestControllerValidationHandler {
    private final ErrorService errorService;

    public RestControllerValidationHandler(ErrorService errorService) {
        this.errorService = errorService;
    }

    // No entity has @Version, so this only happens when an update names an id that has no row
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public void processMissingRow(HttpServletResponse response) throws IOException {
        response.sendError(HttpStatus.NOT_FOUND.value());
    }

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
