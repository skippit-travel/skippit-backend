package com.skippit.provider;

public record SupplierQuote(PriceBreakdown breakdown, int amount, String privateTerms) {
}
