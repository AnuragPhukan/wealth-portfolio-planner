package com.wealth.portfolio.portfolio.dto;

import java.math.BigDecimal;

public record PortfolioMetrics(
    BigDecimal totalInvestedAmount,
    BigDecimal currentMarketValue,
    BigDecimal unrealizedGainLoss,
    BigDecimal percentageReturn
) {
    public static PortfolioMetrics empty() {
        return new PortfolioMetrics(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
