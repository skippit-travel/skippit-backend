package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.model.product.yacht.Translation;
import com.tnt.skipper.nausys.dto.NAUSYS_RestInternationalText;

public class TransformTranslation {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformTranslation() {}

    public static Translation fromNausys(NAUSYS_RestInternationalText dto) {
        if (dto == null) return null;
        return Translation.builder()
                .textEN(dto.getTextEN())
                .textDE(dto.getTextDE())
                .textHR(dto.getTextHR())
                .textIT(dto.getTextIT())
                .textSI(dto.getTextSI())
                .textRU(dto.getTextRU())
                .textCZ(dto.getTextCZ())
                .textFR(dto.getTextFR())
                .textPL(dto.getTextPL())
                .textSK(dto.getTextSK())
                .textNL(dto.getTextNL())
                .textES(dto.getTextES())
                .build();
    }
}
