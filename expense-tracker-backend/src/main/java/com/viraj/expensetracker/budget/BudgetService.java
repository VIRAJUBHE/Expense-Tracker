package com.viraj.expensetracker.budget;

import com.viraj.expensetracker.budget.dto.BudgetRequest;
import com.viraj.expensetracker.budget.dto.BudgetResponse;
import com.viraj.expensetracker.budget.dto.BudgetUsageResponse;
import com.viraj.expensetracker.category.Category;
import com.viraj.expensetracker.category.CategoryService;
import com.viraj.expensetracker.common.exception.BadRequestException;
import com.viraj.expensetracker.common.exception.ResourceNotFoundException;
import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.transaction.TransactionRepository;
import com.viraj.expensetracker.user.CurrentUserService;
import com.viraj.expensetracker.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;
    private final TransactionRepository transactionRepository;
    private final CurrentUserService currentUserService;

    public BudgetService(BudgetRepository budgetRepository, CategoryService categoryService,
                         TransactionRepository transactionRepository, CurrentUserService currentUserService) {
        this.budgetRepository = budgetRepository;
        this.categoryService = categoryService;
        this.transactionRepository = transactionRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public BudgetResponse setBudget(BudgetRequest request) {
        User user = currentUserService.getCurrentUser();
        Category category = categoryService.getVisibleCategory(request.categoryId(), user.getId());
        if (category.getType() != TransactionType.EXPENSE) {
            throw new BadRequestException("Budgets can only be set for expense categories");
        }

        Budget budget = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                        user.getId(), category.getId(), request.month(), request.year())
                .orElseGet(() -> new Budget(user, category, request.monthlyLimit(), request.month(), request.year()));
        budget.setMonthlyLimit(request.monthlyLimit());
        return toResponse(budgetRepository.save(budget));
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> findByPeriod(Integer month, Integer year) {
        User user = currentUserService.getCurrentUser();
        return budgetRepository.findByUserAndPeriod(user.getId(), month, year).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BudgetUsageResponse> usageForPeriod(Integer month, Integer year) {
        User user = currentUserService.getCurrentUser();
        YearMonth period = YearMonth.of(year, month);
        return budgetRepository.findByUserAndPeriod(user.getId(), month, year).stream()
                .map(budget -> toUsageResponse(user.getId(), budget, period))
                .toList();
    }

    @Transactional
    public void delete(Integer budgetId) {
        User user = currentUserService.getCurrentUser();
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
        budgetRepository.delete(budget);
    }

    BudgetUsageResponse toUsageResponse(Integer userId, Budget budget, YearMonth period) {
        LocalDate start = period.atDay(1);
        LocalDate end = period.atEndOfMonth();
        BigDecimal spent = transactionRepository.sumExpenseForCategory(userId, budget.getCategory().getId(), start, end);
        BigDecimal remaining = budget.getMonthlyLimit().subtract(spent);
        BigDecimal percentageUsed = calculatePercentageUsed(spent, budget.getMonthlyLimit());
        return new BudgetUsageResponse(
                budget.getId(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getCategory().getColor(),
                budget.getMonthlyLimit(),
                spent,
                remaining,
                percentageUsed,
                budget.getMonth(),
                budget.getYear()
        );
    }

    BigDecimal calculatePercentageUsed(BigDecimal spent, BigDecimal monthlyLimit) {
        if (monthlyLimit.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return spent.multiply(BigDecimal.valueOf(100)).divide(monthlyLimit, 2, RoundingMode.HALF_UP);
    }

    private BudgetResponse toResponse(Budget budget) {
        return new BudgetResponse(
                budget.getId(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getCategory().getColor(),
                budget.getMonthlyLimit(),
                budget.getMonth(),
                budget.getYear()
        );
    }
}
