package com.viraj.expensetracker.analytics;

import com.viraj.expensetracker.analytics.dto.MonthlyTrendResponse;
import com.viraj.expensetracker.analytics.dto.SpendByCategoryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/spend-by-category")
    List<SpendByCategoryResponse> spendByCategory(@RequestParam(required = false) Integer month,
                                                  @RequestParam(required = false) Integer year) {
        LocalDate today = LocalDate.now();
        return analyticsService.spendByCategory(month == null ? today.getMonthValue() : month,
                year == null ? today.getYear() : year);
    }

    @GetMapping("/monthly-trend")
    List<MonthlyTrendResponse> monthlyTrend(@RequestParam(defaultValue = "6") int months) {
        return analyticsService.monthlyTrend(months);
    }
}
