package com.skippit.service.message;

import com.skippit.dto.validation.ErrorDto;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ErrorService {
    private final MessageSource msgSource;

    public ErrorService(MessageSource msgSource) {
        this.msgSource = msgSource;
    }

    public String get(String code) {
        var currentLocale = LocaleContextHolder.getLocale();
        String msg = msgSource.getMessage(code, null, null, currentLocale);
        if ( msg == null ) {
            msg = msgSource.getMessage("error.param.default", null, null, currentLocale);
        }
        return msg;
    }

    public ErrorDto getError(String code) {
        return new ErrorDto(code, get(code));
    }
}
