package com.wealth.portfolio.analytics.service;

import com.wealth.portfolio.analytics.dto.AllocationResponse;
import com.wealth.portfolio.analytics.dto.AllocationSlice;
import com.wealth.portfolio.analytics.dto.LiveDashboardResponse;
import com.wealth.portfolio.analytics.dto.LiveMarketTick;
import com.wealth.portfolio.analytics.dto.PerformancePoint;
import com.wealth.portfolio.analytics.dto.PortfolioSummaryResponse;
import com.wealth.portfolio.portfolio.dto.PortfolioMetrics;
import com.wealth.portfolio.portfolio.model.AssetHolding;
import com.wealth.portfolio.portfolio.model.AssetType;
import com.wealth.portfolio.portfolio.model.Portfolio;
import com.wealth.portfolio.portfolio.model.RiskProfile;
import com.wealth.portfolio.portfolio.repository.AssetHoldingRepository;
import com.wealth.portfolio.portfolio.service.PortfolioCalculationService;
import com.wealth.portfolio.portfolio.service.PortfolioService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsService {

    private final PortfolioService portfolioService;
    private final AssetHoldingRepository holdingRepository;
    private final PortfolioCalculationService calculationService;

    public AnalyticsService(
        PortfolioService portfolioService,
        AssetHoldingRepository holdingRepository,
        PortfolioCalculationService calculationService
    ) {
        this.portfolioService = portfolioService;
        this.holdingRepository = holdingRepository;
        this.calculationService = calculationService;
    }

    @Transactional(readOnly = true)
    public PortfolioSummaryResponse summary(String email, UUID portfolioId) {
        Portfolio portfolio = portfolioService.findOwnedPortfolio(email, portfolioId);
        List<AssetHolding> holdings = holdings(portfolioId);
        return summaryFrom(portfolio, holdings, calculationService.calculate(holdings), Instant.now());
    }

    @Transactional(readOnly = true)
    public AllocationResponse allocation(String email, UUID portfolioId) {
        portfolioService.findOwnedPortfolio(email, portfolioId);
        return allocationFrom(portfolioId, holdings(portfolioId));
    }

    @Transactional(readOnly = true)
    public List<PerformancePoint> performance(String email, UUID portfolioId) {
        portfolioService.findOwnedPortfolio(email, portfolioId);
        PortfolioMetrics metrics = calculationService.calculate(holdings(portfolioId));
        return performanceFrom(metrics);
    }

    @Transactional(readOnly = true)
    public LiveDashboardResponse liveDashboard(String email, UUID portfolioId) {
        Portfolio portfolio = portfolioService.findOwnedPortfolio(email, portfolioId);
        List<AssetHolding> baseHoldings = holdings(portfolioId);
        Instant now = Instant.now();
        List<LiveMarketTick> marketTicks = liveTicks(baseHoldings, now);
        PortfolioMetrics liveMetrics = liveMetrics(baseHoldings, marketTicks);

        return new LiveDashboardResponse(
            summaryFrom(portfolio, baseHoldings, liveMetrics, now),
            allocationFrom(portfolioId, baseHoldings),
            performanceFrom(liveMetrics),
            marketTicks,
            insights(portfolio, baseHoldings, liveMetrics),
            now
        );
    }

    private List<AssetHolding> holdings(UUID portfolioId) {
        return holdingRepository.findByPortfolioIdOrderByAssetSymbolAsc(portfolioId);
    }

    private PortfolioSummaryResponse summaryFrom(Portfolio portfolio, List<AssetHolding> holdings, PortfolioMetrics metrics, Instant timestamp) {
        String topHolding = holdings.stream()
            .max(Comparator.comparing(this::marketValue))
            .map(AssetHolding::getAssetSymbol)
            .orElse("-");

        return new PortfolioSummaryResponse(
            portfolio.getId(),
            portfolio.getName(),
            portfolio.getBaseCurrency(),
            metrics.totalInvestedAmount(),
            metrics.currentMarketValue(),
            metrics.unrealizedGainLoss(),
            metrics.percentageReturn(),
            holdings.size(),
            topHolding,
            timestamp
        );
    }

    private AllocationResponse allocationFrom(UUID portfolioId, List<AssetHolding> holdings) {
        return new AllocationResponse(
            portfolioId,
            slices(holdings, holding -> holding.getAssetType().name().replace("_", " ")),
            slices(holdings, AssetHolding::getSector),
            slices(holdings, AssetHolding::getRegion)
        );
    }

    private List<AllocationSlice> slices(List<AssetHolding> holdings, Function<AssetHolding, String> classifier) {
        BigDecimal total = holdings.stream().map(this::marketValue).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> grouped = holdings.stream()
            .collect(Collectors.groupingBy(
                classifier,
                LinkedHashMap::new,
                Collectors.reducing(BigDecimal.ZERO, this::marketValue, BigDecimal::add)
            ));

        return grouped.entrySet().stream()
            .map(entry -> new AllocationSlice(
                entry.getKey(),
                money(entry.getValue()),
                total.signum() == 0
                    ? BigDecimal.ZERO
                    : entry.getValue().multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP)
            ))
            .sorted(Comparator.comparing(AllocationSlice::value).reversed())
            .toList();
    }

    private List<PerformancePoint> performanceFrom(PortfolioMetrics metrics) {
        BigDecimal start = metrics.totalInvestedAmount().multiply(BigDecimal.valueOf(0.86));
        BigDecimal end = metrics.currentMarketValue();
        LocalDate firstMonth = LocalDate.now().minusMonths(11).withDayOfMonth(1);

        return java.util.stream.IntStream.range(0, 12)
            .mapToObj(month -> {
                BigDecimal progress = BigDecimal.valueOf(month).divide(BigDecimal.valueOf(11), 6, RoundingMode.HALF_UP);
                BigDecimal trend = start.add(end.subtract(start).multiply(progress));
                BigDecimal cycle = BigDecimal.valueOf(Math.sin(month * 0.85) * 0.025 + 1.0);
                return new PerformancePoint(firstMonth.plusMonths(month), money(trend.multiply(cycle)));
            })
            .toList();
    }

    private List<LiveMarketTick> liveTicks(List<AssetHolding> holdings, Instant now) {
        long seconds = now.getEpochSecond();
        return holdings.stream()
            .map(holding -> {
                double phase = Math.abs(holding.getAssetSymbol().hashCode() % 17);
                double wave = Math.sin(seconds / 7.0 + phase) * 0.0125;
                BigDecimal changePercent = BigDecimal.valueOf(wave * 100).setScale(2, RoundingMode.HALF_UP);
                BigDecimal price = holding.getCurrentPrice().multiply(BigDecimal.valueOf(1 + wave));
                BigDecimal marketValue = holding.getQuantity().multiply(price);
                return new LiveMarketTick(
                    holding.getAssetSymbol(),
                    holding.getAssetName(),
                    price.setScale(2, RoundingMode.HALF_UP),
                    changePercent,
                    money(marketValue)
                );
            })
            .sorted(Comparator.comparing(LiveMarketTick::marketValue).reversed())
            .toList();
    }

    private PortfolioMetrics liveMetrics(List<AssetHolding> holdings, List<LiveMarketTick> ticks) {
        BigDecimal invested = holdings.stream()
            .map(holding -> holding.getQuantity().multiply(holding.getAverageBuyPrice()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal liveValue = ticks.stream()
            .map(LiveMarketTick::marketValue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal gainLoss = liveValue.subtract(invested);
        BigDecimal percentageReturn = invested.signum() == 0
            ? BigDecimal.ZERO
            : gainLoss.multiply(BigDecimal.valueOf(100)).divide(invested, 2, RoundingMode.HALF_UP);

        return new PortfolioMetrics(money(invested), money(liveValue), money(gainLoss), percentageReturn);
    }

    private List<String> insights(Portfolio portfolio, List<AssetHolding> holdings, PortfolioMetrics metrics) {
        BigDecimal total = metrics.currentMarketValue();
        List<String> messages = new java.util.ArrayList<>();
        holdings.stream()
            .max(Comparator.comparing(this::marketValue))
            .ifPresent(top -> {
                if (total.signum() > 0) {
                    BigDecimal concentration = marketValue(top).multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP);
                    if (concentration.compareTo(BigDecimal.valueOf(50)) > 0) {
                        messages.add(top.getAssetSymbol() + " is " + concentration + "% of portfolio value. Review concentration risk.");
                    }
                }
            });

        BigDecimal cashValue = holdings.stream()
            .filter(holding -> holding.getAssetType() == AssetType.CASH)
            .map(this::marketValue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.signum() > 0) {
            BigDecimal cashPercent = cashValue.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP);
            if (cashPercent.compareTo(BigDecimal.valueOf(20)) > 0 && portfolio.getRiskProfile() != RiskProfile.CONSERVATIVE) {
                messages.add("Cash is " + cashPercent + "% of the portfolio. Consider whether idle cash is aligned with your target risk.");
            }
        }

        boolean hasCrypto = holdings.stream().anyMatch(holding -> holding.getAssetType() == AssetType.CRYPTO);
        if (portfolio.getRiskProfile() == RiskProfile.CONSERVATIVE && hasCrypto) {
            messages.add("Crypto exposure may be inconsistent with a conservative portfolio risk profile.");
        }
        if (messages.isEmpty()) {
            messages.add("Portfolio allocation is within current demo policy thresholds.");
        }
        return messages;
    }

    private BigDecimal marketValue(AssetHolding holding) {
        return holding.getQuantity().multiply(holding.getCurrentPrice());
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
