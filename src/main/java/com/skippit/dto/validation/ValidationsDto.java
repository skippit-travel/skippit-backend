package com.skippit.dto.validation;

import com.skippit.dto.RestResponse;
import lombok.Data;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

@Data
public class ValidationsDto implements RestResponse {
    @Serial private static final long serialVersionUID = 1L;

    private List<ErrorDto> errors;

    public ValidationsDto() {}

    public ValidationsDto(List<ErrorDto> errors) {
        this.errors = errors;
    }

    public static ValidationsDto create() {
        return new ValidationsDto();
    }

    public ValidationsDto add(ErrorDto error) {
        if ( errors == null ) {
            errors = new ArrayList<>();
        }
        errors.add(error);
        return this;
    }

    public void addAll(List<ErrorDto> error) {
        if ( errors == null ) {
            errors = new ArrayList<>();
        }
        errors.addAll(error);
    }

    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }
}
