package com.skippit.common;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.Locale;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Translation implements Serializable {
    @NotEmpty
    private String textEN;
    private String textEL;
    private String textDE;
    private String textHR;
    private String textIT;
    private String textSI;
    private String textRU;
    private String textCZ;
    private String textFR;
    private String textPL;
    private String textSK;
    private String textNL;
    private String textES;

    public String get(Locale locale) {
        String text = switch (locale.getLanguage()) {
            case "el" -> textEL;
            case "de" -> textDE;
            case "hr" -> textHR;
            case "it" -> textIT;
            case "si" -> textSI;
            case "ru" -> textRU;
            case "cz" -> textCZ;
            case "fr" -> textFR;
            case "pl" -> textPL;
            case "sk" -> textSK;
            case "nl" -> textNL;
            case "es" -> textES;
            default -> textEN;
        };
        return StringUtils.hasText(text) ? text : textEN;
    }
}
