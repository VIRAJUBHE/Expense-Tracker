package com.viraj.expensetracker.transaction;

import com.viraj.expensetracker.common.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    @Query(value = """
            select t from Transaction t
            join fetch t.category c
            where t.user.id = :userId
              and (:fromDate is null or t.transactionDate >= :fromDate)
              and (:toDate is null or t.transactionDate <= :toDate)
              and (:categoryId is null or c.id = :categoryId)
              and (:type is null or t.type = :type)
            """,
            countQuery = """
            select count(t) from Transaction t
            join t.category c
            where t.user.id = :userId
              and (:fromDate is null or t.transactionDate >= :fromDate)
              and (:toDate is null or t.transactionDate <= :toDate)
              and (:categoryId is null or c.id = :categoryId)
              and (:type is null or t.type = :type)
            """)
    Page<Transaction> search(Integer userId, LocalDate fromDate, LocalDate toDate, Integer categoryId,
                             TransactionType type, Pageable pageable);

    @Query("""
            select coalesce(sum(t.amount), 0)
            from Transaction t
            where t.user.id = :userId
              and t.category.id = :categoryId
              and t.type = com.viraj.expensetracker.common.model.TransactionType.EXPENSE
              and t.transactionDate between :startDate and :endDate
            """)
    BigDecimal sumExpenseForCategory(Integer userId, Integer categoryId, LocalDate startDate, LocalDate endDate);

    Optional<Transaction> findByIdAndUserId(Integer transactionId, Integer userId);
}
