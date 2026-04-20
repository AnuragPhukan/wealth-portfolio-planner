package com.wealth.portfolio.analytics.dto;

import java.math.BigDecimal;

public record LiveMarketTick(
    String symbol,
    String name,
    BigDecimal price,
    BigDecimal changePercent,
    BigDecimal marketValue
) {
}
