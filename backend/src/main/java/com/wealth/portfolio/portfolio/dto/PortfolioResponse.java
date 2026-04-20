package com.wealth.portfolio.portfolio.dto;

import com.wealth.portfolio.portfolio.model.Portfolio;
import com.wealth.portfolio.portfolio.model.RiskProfile;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PortfolioResponse(
    UUID id,
    String name,
    String baseCurrency,
    RiskProfile riskProfile,
    BigDecimal totalInvestedAmount,
    BigDecimal currentMarketValue,
    BigDecimal unrealizedGainLoss,
    BigDecimal percentageReturn,
    Instant createdAt,
    Instant updatedAt
) {
    public static PortfolioResponse from(Portfolio portfolio, PortfolioMetrics metrics) {
        return new PortfolioResponse(
            portfolio.getId(),
            portfolio.getName(),
            portfolio.getBaseCurrency(),
            portfolio.getRiskProfile(),
            metrics.totalInvestedAmount(),
            metrics.currentMarketValue(),
            metrics.unrealizedGainLoss(),
            metrics.percentageReturn(),
            portfolio.getCreatedAt(),
            portfolio.getUpdatedAt()
        );
    }
}
