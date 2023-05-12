package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.repository.product.YachtRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service(YachtService.SPRING_KEY)
public class YachtService extends AbstractService<Yacht, YachtRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.YachtService";

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    @Autowired
    protected YachtService(YachtRepository repo) {
        super(repo);
    }
}
