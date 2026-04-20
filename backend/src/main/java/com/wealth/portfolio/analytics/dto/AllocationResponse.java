package com.wealth.portfolio.analytics.dto;

import java.util.List;
import java.util.UUID;

public record AllocationResponse(
    UUID portfolioId,
    List<AllocationSlice> byAssetType,
    List<AllocationSlice> bySector,
    List<AllocationSlice> byRegion
) {
}
