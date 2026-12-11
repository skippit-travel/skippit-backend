package com.skippit.search;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SitemapResponse(@NotNull List<Long> skippers, @NotNull List<Long> yachts) {}
