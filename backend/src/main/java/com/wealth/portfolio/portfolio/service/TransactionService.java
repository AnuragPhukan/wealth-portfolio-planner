package com.wealth.portfolio.portfolio.service;

import com.wealth.portfolio.audit.service.ActivityService;
import com.wealth.portfolio.portfolio.dto.TransactionRequest;
import com.wealth.portfolio.portfolio.dto.TransactionResponse;
import com.wealth.portfolio.portfolio.model.Portfolio;
import com.wealth.portfolio.portfolio.model.PortfolioTransaction;
import com.wealth.portfolio.portfolio.repository.PortfolioTransactionRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final PortfolioTransactionRepository transactionRepository;
    private final PortfolioService portfolioService;
    private final ActivityService activityService;

    public TransactionService(
        PortfolioTransactionRepository transactionRepository,
        PortfolioService portfolioService,
        ActivityService activityService
    ) {
        this.transactionRepository = transactionRepository;
        this.portfolioService = portfolioService;
        this.activityService = activityService;
    }

    @Transactional
    public TransactionResponse add(String email, UUID portfolioId, TransactionRequest request) {
        Portfolio portfolio = portfolioService.findOwnedPortfolio(email, portfolioId);

        PortfolioTransaction transaction = new PortfolioTransaction();
        transaction.setPortfolio(portfolio);
        transaction.setAssetSymbol(request.assetSymbol().trim().toUpperCase(Locale.ROOT));
        transaction.setType(request.type());
        transaction.setQuantity(request.quantity());
        transaction.setUnitPrice(request.unitPrice());
        transaction.setFees(request.fees());
        transaction.setTransactionDate(request.transactionDate());
        PortfolioTransaction saved = transactionRepository.save(transaction);

        activityService.record(
            portfolio.getUser().getId().toString(),
            "TRANSACTION_RECORDED",
            "TRANSACTION",
            saved.getId().toString(),
            Map.of("symbol", saved.getAssetSymbol(), "type", saved.getType().name())
        );
        return TransactionResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> list(String email, UUID portfolioId) {
        portfolioService.findOwnedPortfolio(email, portfolioId);
        return transactionRepository.findByPortfolioIdOrderByTransactionDateDescCreatedAtDesc(portfolioId).stream()
            .map(TransactionResponse::from)
            .toList();
    }
}
