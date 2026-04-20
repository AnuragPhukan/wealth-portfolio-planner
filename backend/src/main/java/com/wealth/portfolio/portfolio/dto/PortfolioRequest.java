package com.wealth.portfolio.portfolio.dto;

import com.wealth.portfolio.portfolio.model.RiskProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PortfolioRequest(
    @NotBlank(message = "Portfolio name is required")
    @Size(max = 120, message = "Portfolio name must be 120 characters or fewer")
    String name,

    @NotBlank(message = "Base currency is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Base currency must be a three-letter ISO code")
    String baseCurrency,

    @NotNull(message = "Risk profile is required")
    RiskProfile riskProfile
) {
}
