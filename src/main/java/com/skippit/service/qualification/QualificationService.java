package com.skippit.service.qualification;

import com.skippit.model.qualification.Qualification;
import com.skippit.repository.qualification.QualificationRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class QualificationService extends AbstractService<Qualification, QualificationRepository> {
    public QualificationService(QualificationRepository repo) {
        super(repo);
    }
}
