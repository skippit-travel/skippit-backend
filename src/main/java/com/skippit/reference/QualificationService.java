package com.skippit.reference;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class QualificationService extends AbstractService<Qualification, QualificationRepository> {
    public QualificationService(QualificationRepository repo) {
        super(repo);
    }
}
