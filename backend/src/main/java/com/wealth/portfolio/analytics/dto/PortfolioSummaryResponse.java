package com.wealth.portfolio.analytics.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PortfolioSummaryResponse(
    UUID portfolioId,
    String portfolioName,
    String baseCurrency,
    BigDecimal totalInvestedAmount,
    BigDecimal currentMarketValue,
    BigDecimal unrealizedGainLoss,
    BigDecimal percentageReturn,
    int holdingCount,
    String topHoldingSymbol,
    Instant lastUpdated
) {
}
