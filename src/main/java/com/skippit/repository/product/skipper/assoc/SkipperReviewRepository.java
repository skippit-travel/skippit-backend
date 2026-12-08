package com.skippit.repository.product.skipper.assoc;

import com.skippit.model.product.skipper.assoc.SkipperReviewAssoc;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface SkipperReviewRepository extends CrudRepository<SkipperReviewAssoc, SkipperReviewAssoc.ID> {
    List<SkipperReviewAssoc> findAllBySkipperId(Long id);
}
