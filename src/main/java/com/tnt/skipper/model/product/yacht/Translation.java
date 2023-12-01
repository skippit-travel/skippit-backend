package com.tnt.skipper.model.product.yacht;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Translation implements Serializable {
    private String textDE;
    private String textEN;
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
}
