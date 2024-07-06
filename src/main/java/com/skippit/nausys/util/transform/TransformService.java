package com.skippit.nausys.util.transform;

import com.skippit.dto.product.yacht.ServiceDto;
import com.skippit.model.product.yacht.ExtraService;
import com.skippit.nausys.dto.NAUSYS_RestService;

public class TransformService {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformService() {}

    public static ExtraService get(Long id) {
        return ExtraService.builder()
                .nausysId(id)
                .build();
    }

    public static ExtraService fromNausys(NAUSYS_RestService dto) {
        return ExtraService.builder()
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static ServiceDto toDto(ExtraService service) {
        if (service == null) return null;
        return ServiceDto.builder()
                .id(service.getNausysId())
                .name(service.getName().getTextEN())
                .build();
    }
}
