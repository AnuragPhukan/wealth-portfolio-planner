package com.wealth.portfolio.portfolio.controller;

import com.wealth.portfolio.portfolio.dto.HoldingRequest;
import com.wealth.portfolio.portfolio.dto.HoldingResponse;
import com.wealth.portfolio.portfolio.service.HoldingService;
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
@RequestMapping("/api/v1")
public class HoldingController {

    private final HoldingService holdingService;

    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    @PostMapping("/portfolios/{portfolioId}/holdings")
    @ResponseStatus(HttpStatus.CREATED)
    public HoldingResponse add(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable UUID portfolioId,
        @Valid @RequestBody HoldingRequest request
    ) {
        return holdingService.add(userDetails.getUsername(), portfolioId, request);
    }

    @GetMapping("/portfolios/{portfolioId}/holdings")
    public List<HoldingResponse> list(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID portfolioId) {
        return holdingService.list(userDetails.getUsername(), portfolioId);
    }

    @PutMapping("/holdings/{holdingId}")
    public HoldingResponse update(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable UUID holdingId,
        @Valid @RequestBody HoldingRequest request
    ) {
        return holdingService.update(userDetails.getUsername(), holdingId, request);
    }

    @DeleteMapping("/holdings/{holdingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID holdingId) {
        holdingService.delete(userDetails.getUsername(), holdingId);
    }
}
