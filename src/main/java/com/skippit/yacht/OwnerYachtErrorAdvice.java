package com.skippit.yacht;

import com.skippit.provider.AdminProviderGrantsRest;
import com.skippit.provider.OwnerConnectionsRest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

@ControllerAdvice(assignableTypes = {OwnerYachtsRest.class, OwnerYachtReviewsRest.class, AdminYachtReviewsRest.class,
        OwnerConnectionsRest.class, AdminProviderGrantsRest.class})
public class OwnerYachtErrorAdvice {
    private record Reason(String message) {}

    private final JsonMapper jsonMapper;

    public OwnerYachtErrorAdvice(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @ExceptionHandler(ResponseStatusException.class)
    public void explain(ResponseStatusException exception, HttpServletResponse response) throws IOException {
        if (exception.getReason() == null) {
            response.sendError(exception.getStatusCode().value());
            return;
        }
        response.setStatus(exception.getStatusCode().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(), new Reason(exception.getReason()));
    }
}
