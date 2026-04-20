package com.wealth.portfolio.portfolio.controller;

import com.wealth.portfolio.portfolio.dto.PortfolioRequest;
import com.wealth.portfolio.portfolio.dto.PortfolioResponse;
import com.wealth.portfolio.portfolio.service.PortfolioService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/portfolios")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PortfolioResponse create(@AuthenticationPrincipal UserDetails userDetails, @Valid @RequestBody PortfolioRequest request) {
        return portfolioService.create(userDetails.getUsername(), request);
    }

    @GetMapping
    public List<PortfolioResponse> list(@AuthenticationPrincipal UserDetails userDetails) {
        return portfolioService.list(userDetails.getUsername());
    }

    @GetMapping("/{id}")
    public PortfolioResponse get(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID id) {
        return portfolioService.get(userDetails.getUsername(), id);
    }

    @PutMapping("/{id}")
    public PortfolioResponse update(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable UUID id,
        @Valid @RequestBody PortfolioRequest request
    ) {
        return portfolioService.update(userDetails.getUsername(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID id) {
        portfolioService.delete(userDetails.getUsername(), id);
    }
}
