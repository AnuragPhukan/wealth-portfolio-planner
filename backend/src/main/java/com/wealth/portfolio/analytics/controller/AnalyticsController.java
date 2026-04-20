package com.wealth.portfolio.analytics.controller;

import com.wealth.portfolio.analytics.dto.AllocationResponse;
import com.wealth.portfolio.analytics.dto.LiveDashboardResponse;
import com.wealth.portfolio.analytics.dto.PerformancePoint;
import com.wealth.portfolio.analytics.dto.PortfolioSummaryResponse;
import com.wealth.portfolio.analytics.service.AnalyticsService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/portfolio-summary/{portfolioId}")
    public PortfolioSummaryResponse summary(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID portfolioId) {
        return analyticsService.summary(userDetails.getUsername(), portfolioId);
    }

    @GetMapping("/allocation/{portfolioId}")
    public AllocationResponse allocation(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID portfolioId) {
        return analyticsService.allocation(userDetails.getUsername(), portfolioId);
    }

    @GetMapping("/performance/{portfolioId}")
    public List<PerformancePoint> performance(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID portfolioId) {
        return analyticsService.performance(userDetails.getUsername(), portfolioId);
    }

    @GetMapping("/live-dashboard/{portfolioId}")
    public LiveDashboardResponse liveDashboard(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID portfolioId) {
        return analyticsService.liveDashboard(userDetails.getUsername(), portfolioId);
    }
}
