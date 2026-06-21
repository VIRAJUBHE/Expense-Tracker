package com.viraj.expensetracker.recurring;

import com.viraj.expensetracker.category.Category;
import com.viraj.expensetracker.category.CategoryService;
import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.transaction.TransactionRepository;
import com.viraj.expensetracker.user.CurrentUserService;
import com.viraj.expensetracker.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecurringTransactionServiceTest {

    @Mock
    private RecurringTransactionRepository recurringRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryService categoryService;

    @Mock
    private CurrentUserService currentUserService;

    @Test
    void generateDueTransactionsCreatesEntriesUntilRuleIsCurrent() {
        RecurringTransactionService service = new RecurringTransactionService(
                recurringRepository, transactionRepository, categoryService, currentUserService);
        User user = new User("Viraj", "viraj@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 1);
        Category category = new Category(user, "Rent", TransactionType.EXPENSE, "#8B5CF6");
        ReflectionTestUtils.setField(category, "id", 20);
        RecurringTransaction rule = new RecurringTransaction(
                user,
                category,
                new BigDecimal("12000.00"),
                TransactionType.EXPENSE,
                RecurringFrequency.MONTHLY,
                LocalDate.of(2026, 4, 5),
                true,
                "Monthly rent"
        );
        ReflectionTestUtils.setField(rule, "id", 7);
        when(recurringRepository.findByActiveTrueAndNextRunDateLessThanEqual(LocalDate.of(2026, 6, 21)))
                .thenReturn(List.of(rule));

        int generated = service.generateDueTransactions(LocalDate.of(2026, 6, 21));

        assertThat(generated).isEqualTo(3);
        assertThat(rule.getNextRunDate()).isEqualTo(LocalDate.of(2026, 7, 5));
        ArgumentCaptor<com.viraj.expensetracker.transaction.Transaction> captor = ArgumentCaptor.forClass(com.viraj.expensetracker.transaction.Transaction.class);
        verify(transactionRepository, times(3)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting("recurringId").containsOnly(7);
    }

    @Test
    void nextDateAdvancesByFrequency() {
        RecurringTransactionService service = new RecurringTransactionService(
                recurringRepository, transactionRepository, categoryService, currentUserService);

        assertThat(service.nextDate(LocalDate.of(2026, 6, 21), RecurringFrequency.DAILY)).isEqualTo(LocalDate.of(2026, 6, 22));
        assertThat(service.nextDate(LocalDate.of(2026, 6, 21), RecurringFrequency.WEEKLY)).isEqualTo(LocalDate.of(2026, 6, 28));
        assertThat(service.nextDate(LocalDate.of(2026, 6, 21), RecurringFrequency.MONTHLY)).isEqualTo(LocalDate.of(2026, 7, 21));
    }
}
