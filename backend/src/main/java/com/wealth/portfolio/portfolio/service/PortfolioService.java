package com.wealth.portfolio.portfolio.service;

import com.wealth.portfolio.audit.service.ActivityService;
import com.wealth.portfolio.common.exception.ResourceNotFoundException;
import com.wealth.portfolio.portfolio.dto.PortfolioRequest;
import com.wealth.portfolio.portfolio.dto.PortfolioResponse;
import com.wealth.portfolio.portfolio.model.AssetHolding;
import com.wealth.portfolio.portfolio.model.Portfolio;
import com.wealth.portfolio.portfolio.repository.AssetHoldingRepository;
import com.wealth.portfolio.portfolio.repository.PortfolioRepository;
import com.wealth.portfolio.portfolio.repository.PortfolioTransactionRepository;
import com.wealth.portfolio.user.model.AppUser;
import com.wealth.portfolio.user.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final AssetHoldingRepository holdingRepository;
    private final PortfolioTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final PortfolioCalculationService calculationService;
    private final ActivityService activityService;

    public PortfolioService(
        PortfolioRepository portfolioRepository,
        AssetHoldingRepository holdingRepository,
        PortfolioTransactionRepository transactionRepository,
        UserRepository userRepository,
        PortfolioCalculationService calculationService,
        ActivityService activityService
    ) {
        this.portfolioRepository = portfolioRepository;
        this.holdingRepository = holdingRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.calculationService = calculationService;
        this.activityService = activityService;
    }

    @Transactional
    public PortfolioResponse create(String email, PortfolioRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Portfolio portfolio = new Portfolio();
        portfolio.setUser(user);
        portfolio.setName(request.name().trim());
        portfolio.setBaseCurrency(request.baseCurrency().toUpperCase(Locale.ROOT));
        portfolio.setRiskProfile(request.riskProfile());
        Portfolio saved = portfolioRepository.save(portfolio);

        activityService.record(user.getId().toString(), "PORTFOLIO_CREATED", "PORTFOLIO", saved.getId().toString(), Map.of("name", saved.getName()));
        return PortfolioResponse.from(saved, calculationService.calculate(List.of()));
    }

    @Transactional(readOnly = true)
    public List<PortfolioResponse> list(String email) {
        return portfolioRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email).stream()
            .map(portfolio -> {
                List<AssetHolding> holdings = holdingRepository.findByPortfolioIdOrderByAssetSymbolAsc(portfolio.getId());
                return PortfolioResponse.from(portfolio, calculationService.calculate(holdings));
            })
            .toList();
    }

    @Transactional(readOnly = true)
    public PortfolioResponse get(String email, UUID id) {
        Portfolio portfolio = findOwnedPortfolio(email, id);
        List<AssetHolding> holdings = holdingRepository.findByPortfolioIdOrderByAssetSymbolAsc(id);
        return PortfolioResponse.from(portfolio, calculationService.calculate(holdings));
    }

    @Transactional
    public PortfolioResponse update(String email, UUID id, PortfolioRequest request) {
        Portfolio portfolio = findOwnedPortfolio(email, id);
        portfolio.setName(request.name().trim());
        portfolio.setBaseCurrency(request.baseCurrency().toUpperCase(Locale.ROOT));
        portfolio.setRiskProfile(request.riskProfile());
        Portfolio saved = portfolioRepository.save(portfolio);

        activityService.record(saved.getUser().getId().toString(), "PORTFOLIO_UPDATED", "PORTFOLIO", saved.getId().toString(), Map.of("name", saved.getName()));
        return PortfolioResponse.from(saved, calculationService.calculate(holdingRepository.findByPortfolioIdOrderByAssetSymbolAsc(id)));
    }

    @Transactional
    public void delete(String email, UUID id) {
        Portfolio portfolio = findOwnedPortfolio(email, id);
        transactionRepository.deleteByPortfolioId(id);
        holdingRepository.deleteByPortfolioId(id);
        portfolioRepository.delete(portfolio);
        activityService.record(portfolio.getUser().getId().toString(), "PORTFOLIO_DELETED", "PORTFOLIO", id.toString(), Map.of("name", portfolio.getName()));
    }

    @Transactional(readOnly = true)
    public Portfolio findOwnedPortfolio(String email, UUID portfolioId) {
        return portfolioRepository.findByIdAndUserEmailIgnoreCase(portfolioId, email)
            .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found"));
    }
}
