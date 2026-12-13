package com.skippit.config.rest;

import com.skippit.booking.QuoteConflictException;
import com.skippit.common.ErrorDto;
import com.skippit.common.ErrorService;
import com.skippit.common.ValidationsDto;
import jakarta.servlet.http.HttpServletResponse;
import org.hibernate.StaleObjectStateException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;

@ControllerAdvice
public class RestControllerValidationHandler {
    private record Reason(String message) {}

    private final ErrorService errorService;
    private final JsonMapper jsonMapper;

    public RestControllerValidationHandler(ErrorService errorService, JsonMapper jsonMapper) {
        this.errorService = errorService;
        this.jsonMapper = jsonMapper;
    }

    // No entity has @Version. A merge of an id with no row fails with a bare StaleObjectStateException,
    // while a row that another transaction deleted before flush fails with a StaleStateException row count
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public void processStaleRow(ObjectOptimisticLockingFailureException exception, HttpServletResponse response)
            throws IOException {
        var status = exception.getRootCause() instanceof StaleObjectStateException ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
        response.sendError(status.value());
    }

    @ExceptionHandler(QuoteConflictException.class)
    public void processQuoteConflict(QuoteConflictException exception, HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.CONFLICT.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(), new Reason(exception.getReason()));
    }

    @ExceptionHandler(ObjectRetrievalFailureException.class)
    public void processUnknownReference(HttpServletResponse response) throws IOException {
        response.sendError(HttpStatus.BAD_REQUEST.value());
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
