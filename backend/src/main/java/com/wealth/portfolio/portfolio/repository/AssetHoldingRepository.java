package com.wealth.portfolio.portfolio.repository;

import com.wealth.portfolio.portfolio.model.AssetHolding;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetHoldingRepository extends JpaRepository<AssetHolding, UUID> {

    List<AssetHolding> findByPortfolioIdOrderByAssetSymbolAsc(UUID portfolioId);

    Optional<AssetHolding> findByIdAndPortfolioUserEmailIgnoreCase(UUID id, String email);

    void deleteByPortfolioId(UUID portfolioId);
}
