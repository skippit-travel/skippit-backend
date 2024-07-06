package com.skippit.service.qualification;

import com.skippit.model.qualification.Qualification;
import com.skippit.repository.qualification.QualificationRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(QualificationService.SPRING_KEY)
public class QualificationService extends AbstractService<Qualification, QualificationRepository> {
    public static final String SPRING_KEY = "com.skippit.service.qualification.QualificationService";

    /**
     * Constructor
     *
     * @param repo QualificationRepository
     */
    @Autowired
    public QualificationService(QualificationRepository repo) {
        super(repo);
    }
}
