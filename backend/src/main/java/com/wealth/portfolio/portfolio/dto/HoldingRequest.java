package com.wealth.portfolio.portfolio.dto;

import com.wealth.portfolio.portfolio.model.AssetType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record HoldingRequest(
    @NotBlank(message = "Asset symbol is required")
    @Size(max = 32, message = "Asset symbol must be 32 characters or fewer")
    String assetSymbol,

    @NotBlank(message = "Asset name is required")
    @Size(max = 160, message = "Asset name must be 160 characters or fewer")
    String assetName,

    @NotNull(message = "Asset type is required")
    AssetType assetType,

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.000001", message = "Quantity must be greater than zero")
    BigDecimal quantity,

    @NotNull(message = "Average buy price is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Average buy price must be greater than zero")
    BigDecimal averageBuyPrice,

    @NotNull(message = "Current price is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Current price must be greater than zero")
    BigDecimal currentPrice,

    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a three-letter ISO code")
    String currency,

    @Size(max = 80, message = "Sector must be 80 characters or fewer")
    String sector,

    @Size(max = 80, message = "Region must be 80 characters or fewer")
    String region
) {
}
