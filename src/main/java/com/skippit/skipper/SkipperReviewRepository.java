package com.skippit.skipper;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface SkipperReviewRepository extends CrudRepository<SkipperReviewAssoc, SkipperReviewAssoc.ID> {
    List<SkipperReviewAssoc> findAllBySkipperIdAndReviewBookingIsNotNullOrderByReviewInsertedAtDesc(Long id);
}
