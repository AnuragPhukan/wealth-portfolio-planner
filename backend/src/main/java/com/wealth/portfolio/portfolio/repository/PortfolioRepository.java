package com.wealth.portfolio.portfolio.repository;

import com.wealth.portfolio.portfolio.model.Portfolio;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioRepository extends JpaRepository<Portfolio, UUID> {

    List<Portfolio> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    Optional<Portfolio> findByIdAndUserEmailIgnoreCase(UUID id, String email);
}
