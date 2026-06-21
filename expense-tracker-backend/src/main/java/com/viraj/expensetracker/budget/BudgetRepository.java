package com.viraj.expensetracker.budget;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Integer> {

    Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(Integer userId, Integer categoryId, Integer month, Integer year);

    Optional<Budget> findByIdAndUserId(Integer budgetId, Integer userId);

    @Query("""
            select b from Budget b
            join fetch b.category c
            where b.user.id = :userId and b.month = :month and b.year = :year
            order by c.name asc
            """)
    List<Budget> findByUserAndPeriod(Integer userId, Integer month, Integer year);
}
