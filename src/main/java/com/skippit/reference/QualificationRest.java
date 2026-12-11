package com.skippit.reference;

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

    @PostMapping
    public AdminQualificationResponse post(@RequestBody AdminQualificationDto dto) {
        logger.info("Admin: Creating licence");

        return AdminQualificationResponse.from(qualificationService.save(TransformQualification.fromDtoAdmin(null, dto)));
    }

    @PutMapping("/{id}")
    public AdminQualificationResponse put(@PathVariable Long id, @RequestBody AdminQualificationDto dto) {
        logger.info("Admin: Updating licence {}", id);

        return AdminQualificationResponse.from(qualificationService.update(TransformQualification.fromDtoAdmin(id, dto)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        qualificationService.softDelete(id);
    }
}
