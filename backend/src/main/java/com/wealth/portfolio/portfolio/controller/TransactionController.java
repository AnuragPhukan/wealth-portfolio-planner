package com.wealth.portfolio.portfolio.controller;

import com.wealth.portfolio.portfolio.dto.TransactionRequest;
import com.wealth.portfolio.portfolio.dto.TransactionResponse;
import com.wealth.portfolio.portfolio.service.TransactionService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/portfolios/{portfolioId}/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse add(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable UUID portfolioId,
        @Valid @RequestBody TransactionRequest request
    ) {
        return transactionService.add(userDetails.getUsername(), portfolioId, request);
    }

    @GetMapping
    public List<TransactionResponse> list(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID portfolioId) {
        return transactionService.list(userDetails.getUsername(), portfolioId);
    }
}
