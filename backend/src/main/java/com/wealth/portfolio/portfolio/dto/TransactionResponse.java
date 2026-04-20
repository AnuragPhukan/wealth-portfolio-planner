package com.wealth.portfolio.portfolio.dto;

import com.wealth.portfolio.portfolio.model.PortfolioTransaction;
import com.wealth.portfolio.portfolio.model.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
    UUID id,
    UUID portfolioId,
    String assetSymbol,
    TransactionType type,
    BigDecimal quantity,
    BigDecimal unitPrice,
    BigDecimal fees,
    LocalDate transactionDate,
    Instant createdAt
) {
    public static TransactionResponse from(PortfolioTransaction transaction) {
        return new TransactionResponse(
            transaction.getId(),
            transaction.getPortfolio().getId(),
            transaction.getAssetSymbol(),
            transaction.getType(),
            transaction.getQuantity(),
            transaction.getUnitPrice(),
            transaction.getFees(),
            transaction.getTransactionDate(),
            transaction.getCreatedAt()
        );
    }
}
