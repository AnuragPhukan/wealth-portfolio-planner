package com.wealth.portfolio.portfolio.dto;

import com.wealth.portfolio.portfolio.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
    @NotBlank(message = "Asset symbol is required")
    @Size(max = 32, message = "Asset symbol must be 32 characters or fewer")
    String assetSymbol,

    @NotNull(message = "Transaction type is required")
    TransactionType type,

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.000001", message = "Quantity must be greater than zero")
    BigDecimal quantity,

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Unit price must be greater than zero")
    BigDecimal unitPrice,

    @NotNull(message = "Fees are required")
    @DecimalMin(value = "0.00", message = "Fees cannot be negative")
    BigDecimal fees,

    @NotNull(message = "Transaction date is required")
    LocalDate transactionDate
) {
}
