package com.wealth.portfolio.portfolio.dto;

import com.wealth.portfolio.portfolio.model.AssetHolding;
import com.wealth.portfolio.portfolio.model.AssetType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

public record HoldingResponse(
    UUID id,
    UUID portfolioId,
    String assetSymbol,
    String assetName,
    AssetType assetType,
    BigDecimal quantity,
    BigDecimal averageBuyPrice,
    BigDecimal currentPrice,
    String currency,
    String sector,
    String region,
    BigDecimal investedAmount,
    BigDecimal marketValue,
    BigDecimal gainLoss,
    BigDecimal returnPercent,
    Instant createdAt,
    Instant updatedAt
) {
    public static HoldingResponse from(AssetHolding holding) {
        BigDecimal invested = holding.getQuantity().multiply(holding.getAverageBuyPrice());
        BigDecimal marketValue = holding.getQuantity().multiply(holding.getCurrentPrice());
        BigDecimal gainLoss = marketValue.subtract(invested);
        BigDecimal returnPercent = invested.signum() == 0
            ? BigDecimal.ZERO
            : gainLoss.multiply(BigDecimal.valueOf(100)).divide(invested, 2, RoundingMode.HALF_UP);

        return new HoldingResponse(
            holding.getId(),
            holding.getPortfolio().getId(),
            holding.getAssetSymbol(),
            holding.getAssetName(),
            holding.getAssetType(),
            holding.getQuantity(),
            holding.getAverageBuyPrice(),
            holding.getCurrentPrice(),
            holding.getCurrency(),
            holding.getSector(),
            holding.getRegion(),
            invested.setScale(2, RoundingMode.HALF_UP),
            marketValue.setScale(2, RoundingMode.HALF_UP),
            gainLoss.setScale(2, RoundingMode.HALF_UP),
            returnPercent,
            holding.getCreatedAt(),
            holding.getUpdatedAt()
        );
    }
}
