package com.viraj.expensetracker.budget;

import com.viraj.expensetracker.budget.dto.BudgetUsageResponse;
import com.viraj.expensetracker.category.Category;
import com.viraj.expensetracker.category.CategoryService;
import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.transaction.TransactionRepository;
import com.viraj.expensetracker.user.CurrentUserService;
import com.viraj.expensetracker.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryService categoryService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Test
    void calculatePercentageUsedRoundsToTwoDecimals() {
        BudgetService service = new BudgetService(budgetRepository, categoryService, transactionRepository, currentUserService);

        BigDecimal percentage = service.calculatePercentageUsed(new BigDecimal("333.33"), new BigDecimal("1000.00"));

        assertThat(percentage).isEqualByComparingTo(new BigDecimal("33.33"));
    }

    @Test
    void toUsageResponseCalculatesSpendRemainingAndPercentage() {
        BudgetService service = new BudgetService(budgetRepository, categoryService, transactionRepository, currentUserService);
        User user = new User("Viraj", "viraj@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 1);
        Category category = new Category(user, "Food", TransactionType.EXPENSE, "#EF4444");
        ReflectionTestUtils.setField(category, "id", 10);
        Budget budget = new Budget(user, category, new BigDecimal("5000.00"), 6, 2026);
        ReflectionTestUtils.setField(budget, "id", 99);

        when(transactionRepository.sumExpenseForCategory(1, 10, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30)))
                .thenReturn(new BigDecimal("1250.00"));

        BudgetUsageResponse response = service.toUsageResponse(1, budget, YearMonth.of(2026, 6));

        assertThat(response.spent()).isEqualByComparingTo(new BigDecimal("1250.00"));
        assertThat(response.remaining()).isEqualByComparingTo(new BigDecimal("3750.00"));
        assertThat(response.percentageUsed()).isEqualByComparingTo(new BigDecimal("25.00"));
    }
}
