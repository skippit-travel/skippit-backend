package com.skippit.nausys;

import com.skippit.common.AbstractService;
import com.skippit.nausys.dto.NAUSYS_RestCharterCompany;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NssCharterCompanyService extends AbstractService<NssCharterCompany, NssCharterCompanyRepository> {
    public NssCharterCompanyService(NssCharterCompanyRepository repo) {
        super(repo);
    }

    public void saveCompanies(List<NAUSYS_RestCharterCompany> companies) {
        save(companies.stream().map(TransformNssCharterCompany::fromNausys).toList());
    }
}
