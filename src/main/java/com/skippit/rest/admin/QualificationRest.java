package com.skippit.rest.admin;

import com.skippit.dto.qualification.AdminQualificationResponse;
import com.skippit.dto.qualification.QualificationDto;
import com.skippit.model.qualification.Qualification;
import com.skippit.service.qualification.QualificationService;
import com.skippit.transform.product.skipper.TransformQualification;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/admin/qualifications")
public class QualificationRest {
    private final Logger logger = LoggerFactory.getLogger(QualificationRest.class);

    private final QualificationService qualificationService;

    public QualificationRest(QualificationService qualificationService) {
        this.qualificationService = qualificationService;
    }

    @GetMapping
    public List<AdminQualificationResponse> get() {
        logger.info("Admin: Fetching all licences");

        return qualificationService.findAll()
                .stream()
                .map(AdminQualificationResponse::from)
                .collect(Collectors.toList());
    }

    @PutMapping
    public List<AdminQualificationResponse> put(@RequestBody List<QualificationDto> dtos) {
        logger.info("Admin: Saving licences");

        if ( !ListUtils.isEmpty(dtos) ) {
            List<Qualification> licences = dtos
                    .stream()
                    .map(TransformQualification::fromDtoAdmin)
                    .collect(Collectors.toList());
            qualificationService.save(licences);
        }

        return qualificationService
                .findAll()
                .stream()
                .map(AdminQualificationResponse::from)
                .collect(Collectors.toList());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        qualificationService.softDelete(id);
    }
}
