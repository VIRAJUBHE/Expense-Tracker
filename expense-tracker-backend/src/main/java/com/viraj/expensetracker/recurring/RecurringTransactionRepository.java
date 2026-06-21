package com.viraj.expensetracker.recurring;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, Integer> {
    List<RecurringTransaction> findByUserIdOrderByNextRunDateAsc(Integer userId);

    Optional<RecurringTransaction> findByIdAndUserId(Integer recurringId, Integer userId);

    List<RecurringTransaction> findByActiveTrueAndNextRunDateLessThanEqual(LocalDate date);
}
