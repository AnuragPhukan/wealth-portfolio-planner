package com.wealth.portfolio.portfolio.service;

import com.wealth.portfolio.audit.service.ActivityService;
import com.wealth.portfolio.common.exception.ResourceNotFoundException;
import com.wealth.portfolio.portfolio.dto.HoldingRequest;
import com.wealth.portfolio.portfolio.dto.HoldingResponse;
import com.wealth.portfolio.portfolio.model.AssetHolding;
import com.wealth.portfolio.portfolio.model.Portfolio;
import com.wealth.portfolio.portfolio.repository.AssetHoldingRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HoldingService {

    private final AssetHoldingRepository holdingRepository;
    private final PortfolioService portfolioService;
    private final ActivityService activityService;

    public HoldingService(
        AssetHoldingRepository holdingRepository,
        PortfolioService portfolioService,
        ActivityService activityService
    ) {
        this.holdingRepository = holdingRepository;
        this.portfolioService = portfolioService;
        this.activityService = activityService;
    }

    @Transactional
    public HoldingResponse add(String email, UUID portfolioId, HoldingRequest request) {
        Portfolio portfolio = portfolioService.findOwnedPortfolio(email, portfolioId);
        AssetHolding holding = new AssetHolding();
        applyRequest(holding, request);
        holding.setPortfolio(portfolio);
        AssetHolding saved = holdingRepository.save(holding);

        activityService.record(portfolio.getUser().getId().toString(), "HOLDING_ADDED", "HOLDING", saved.getId().toString(), Map.of("symbol", saved.getAssetSymbol()));
        return HoldingResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<HoldingResponse> list(String email, UUID portfolioId) {
        portfolioService.findOwnedPortfolio(email, portfolioId);
        return holdingRepository.findByPortfolioIdOrderByAssetSymbolAsc(portfolioId).stream()
            .map(HoldingResponse::from)
            .toList();
    }

    @Transactional
    public HoldingResponse update(String email, UUID holdingId, HoldingRequest request) {
        AssetHolding holding = holdingRepository.findByIdAndPortfolioUserEmailIgnoreCase(holdingId, email)
            .orElseThrow(() -> new ResourceNotFoundException("Holding not found"));
        applyRequest(holding, request);
        AssetHolding saved = holdingRepository.save(holding);

        activityService.record(saved.getPortfolio().getUser().getId().toString(), "HOLDING_UPDATED", "HOLDING", saved.getId().toString(), Map.of("symbol", saved.getAssetSymbol()));
        return HoldingResponse.from(saved);
    }

    @Transactional
    public void delete(String email, UUID holdingId) {
        AssetHolding holding = holdingRepository.findByIdAndPortfolioUserEmailIgnoreCase(holdingId, email)
            .orElseThrow(() -> new ResourceNotFoundException("Holding not found"));
        holdingRepository.delete(holding);
        activityService.record(holding.getPortfolio().getUser().getId().toString(), "HOLDING_DELETED", "HOLDING", holdingId.toString(), Map.of("symbol", holding.getAssetSymbol()));
    }

    private void applyRequest(AssetHolding holding, HoldingRequest request) {
        holding.setAssetSymbol(request.assetSymbol().trim().toUpperCase(Locale.ROOT));
        holding.setAssetName(request.assetName().trim());
        holding.setAssetType(request.assetType());
        holding.setQuantity(request.quantity());
        holding.setAverageBuyPrice(request.averageBuyPrice());
        holding.setCurrentPrice(request.currentPrice());
        holding.setCurrency(request.currency().toUpperCase(Locale.ROOT));
        holding.setSector(blankToDefault(request.sector(), "Unclassified"));
        holding.setRegion(blankToDefault(request.region(), "Global"));
    }

    private String blankToDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
