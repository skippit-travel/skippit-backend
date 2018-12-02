package com.tnt.skipper.service.message;

import com.tnt.skipper.dto.validation.ErrorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 *
 * @author TnT
 *
 */
@Service(ErrorMessageService.SPRING_KEY)
public class ErrorMessageService {

    public static final String SPRING_KEY = "com.tnt.skipper.service.message.ErrorMessageService";

    private MessageSource msgSource;

    /**
     * Constructor
     *
     * @param msgSource
     */
    @Autowired
    public ErrorMessageService(MessageSource msgSource) {
        this.msgSource = msgSource;
    }

    /**
     *
     * @param code
     * @return
     */
    public String get(String code) {
        Locale currentLocale = LocaleContextHolder.getLocale();
        String msg = msgSource.getMessage(code, null, null, currentLocale);
        if ( msg == null ) {
            msg = msgSource.getMessage("error.param.default", null, null, currentLocale);
        }
        return msg;
    }

    /**
     *
     * @param code
     * @return
     */
    public ErrorDto getError(String code) {
        return new ErrorDto(code, get(code));
    }
}
