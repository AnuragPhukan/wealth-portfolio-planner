package com.wealth.portfolio.analytics.dto;

import java.time.Instant;
import java.util.List;

public record LiveDashboardResponse(
    PortfolioSummaryResponse summary,
    AllocationResponse allocation,
    List<PerformancePoint> performance,
    List<LiveMarketTick> marketTicks,
    List<String> insights,
    Instant generatedAt
) {
}
