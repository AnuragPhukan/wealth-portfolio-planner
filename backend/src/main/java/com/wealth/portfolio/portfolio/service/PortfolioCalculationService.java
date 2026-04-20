package com.wealth.portfolio.portfolio.service;

import com.wealth.portfolio.portfolio.dto.PortfolioMetrics;
import com.wealth.portfolio.portfolio.model.AssetHolding;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PortfolioCalculationService {

    public PortfolioMetrics calculate(List<AssetHolding> holdings) {
        BigDecimal invested = holdings.stream()
            .map(holding -> holding.getQuantity().multiply(holding.getAverageBuyPrice()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal marketValue = holdings.stream()
            .map(holding -> holding.getQuantity().multiply(holding.getCurrentPrice()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gainLoss = marketValue.subtract(invested);
        BigDecimal percentageReturn = invested.signum() == 0
            ? BigDecimal.ZERO
            : gainLoss.multiply(BigDecimal.valueOf(100)).divide(invested, 2, RoundingMode.HALF_UP);

        return new PortfolioMetrics(
            invested.setScale(2, RoundingMode.HALF_UP),
            marketValue.setScale(2, RoundingMode.HALF_UP),
            gainLoss.setScale(2, RoundingMode.HALF_UP),
            percentageReturn
        );
    }
}
