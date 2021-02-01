package com.tnt.skipper.service.qualification;

import com.tnt.skipper.model.qualification.Qualification;
import com.tnt.skipper.repository.qualification.QualificationRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(QualificationService.SPRING_KEY)
public class QualificationService extends AbstractService<Qualification, QualificationRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.qualification.QualificationService";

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
