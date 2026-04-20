package com.wealth.portfolio.portfolio.repository;

import com.wealth.portfolio.portfolio.model.PortfolioTransaction;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioTransactionRepository extends JpaRepository<PortfolioTransaction, UUID> {

    List<PortfolioTransaction> findByPortfolioIdOrderByTransactionDateDescCreatedAtDesc(UUID portfolioId);

    void deleteByPortfolioId(UUID portfolioId);
}
