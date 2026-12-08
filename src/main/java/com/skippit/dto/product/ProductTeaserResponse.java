package com.skippit.dto.product;

import com.skippit.dto.product.crew.CrewTeaserResponse;
import com.skippit.dto.product.yacht.YachtTeaserResponse;
import com.skippit.model.product.Product;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.service.file.storage.MediaUrls;

public interface ProductTeaserResponse {
    static ProductTeaserResponse from(Product product, MediaUrls mediaUrls) {
        if (product instanceof Crew crew) return CrewTeaserResponse.from(crew, mediaUrls);
        if (product instanceof Yacht yacht) return YachtTeaserResponse.from(yacht);
        return null;
    }
}
