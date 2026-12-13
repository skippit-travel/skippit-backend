package com.skippit.product;

import com.skippit.skipper.Skipper;
import com.skippit.skipper.SkipperTeaserResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtTeaserResponse;

public interface ProductTeaserResponse {
    static ProductTeaserResponse from(Product product, MediaUrls mediaUrls) {
        if (product instanceof Skipper skipper) return SkipperTeaserResponse.from(skipper, mediaUrls);
        if (product instanceof Yacht yacht) return YachtTeaserResponse.from(yacht, mediaUrls);
        return null;
    }
}
