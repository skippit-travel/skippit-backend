package com.tnt.skipper.service.message;

import com.tnt.skipper.dto.validation.ErrorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

/**
 * @author TnT
 */
// TODO: Refactor this class to ErrorUtils. It does not need to be a service since we don't really need the messages, since we do translations in front end
@Service(ErrorService.SPRING_KEY)
public class ErrorService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.message.ErrorService";

    private final MessageSource msgSource;

    /**
     * Constructor
     *
     * @param msgSource MessageSource
     */
    @Autowired
    public ErrorService(MessageSource msgSource) {
        this.msgSource = msgSource;
    }

    /**
     * Get error message from code
     *
     * @param code Validation error code
     * @return Error message
     */
    public String get(String code) {
        var currentLocale = LocaleContextHolder.getLocale();
        String msg = msgSource.getMessage(code, null, null, currentLocale);
        if ( msg == null ) {
            msg = msgSource.getMessage("error.param.default", null, null, currentLocale);
        }
        return msg;
    }

    /**
     * Get ErrorDto by code
     *
     * @param code Validation error code
     * @return ErrorDto
     */
    public ErrorDto getError(String code) {
        return new ErrorDto(code, get(code));
    }
}
