package com.viraj.expensetracker.analytics;

import com.viraj.expensetracker.analytics.dto.MonthlyTrendResponse;
import com.viraj.expensetracker.analytics.dto.MonthlyTypeTotal;
import com.viraj.expensetracker.analytics.dto.SpendByCategoryResponse;
import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.transaction.TransactionRepository;
import com.viraj.expensetracker.user.CurrentUserService;
import com.viraj.expensetracker.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final TransactionRepository transactionRepository;
    private final CurrentUserService currentUserService;

    public AnalyticsService(TransactionRepository transactionRepository, CurrentUserService currentUserService) {
        this.transactionRepository = transactionRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<SpendByCategoryResponse> spendByCategory(Integer month, Integer year) {
        User user = currentUserService.getCurrentUser();
        YearMonth period = YearMonth.of(year, month);
        return transactionRepository.spendByCategory(user.getId(), period.atDay(1), period.atEndOfMonth());
    }

    @Transactional(readOnly = true)
    public List<MonthlyTrendResponse> monthlyTrend(int months) {
        User user = currentUserService.getCurrentUser();
        int safeMonths = Math.max(1, Math.min(months, 24));
        YearMonth end = YearMonth.now();
        YearMonth start = end.minusMonths(safeMonths - 1L);
        List<MonthlyTypeTotal> totals = transactionRepository.monthlyTotals(user.getId(), start.atDay(1), end.atEndOfMonth());

        Map<String, MonthlyTrendResponse> byPeriod = new HashMap<>();
        for (MonthlyTypeTotal total : totals) {
            String key = key(total.year(), total.month());
            MonthlyTrendResponse current = byPeriod.getOrDefault(
                    key,
                    new MonthlyTrendResponse(total.year(), total.month(), BigDecimal.ZERO, BigDecimal.ZERO)
            );
            byPeriod.put(key, total.type() == TransactionType.INCOME
                    ? new MonthlyTrendResponse(total.year(), total.month(), total.total(), current.expense())
                    : new MonthlyTrendResponse(total.year(), total.month(), current.income(), total.total()));
        }

        List<MonthlyTrendResponse> trend = new ArrayList<>();
        for (int i = 0; i < safeMonths; i++) {
            YearMonth period = start.plusMonths(i);
            trend.add(byPeriod.getOrDefault(
                    key(period.getYear(), period.getMonthValue()),
                    new MonthlyTrendResponse(period.getYear(), period.getMonthValue(), BigDecimal.ZERO, BigDecimal.ZERO)
            ));
        }
        return trend;
    }

    private String key(Integer year, Integer month) {
        return year + "-" + month;
    }
}
