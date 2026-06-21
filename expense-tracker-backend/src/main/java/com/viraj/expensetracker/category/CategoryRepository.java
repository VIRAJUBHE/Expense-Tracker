package com.viraj.expensetracker.category;

import com.viraj.expensetracker.common.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    @Query("""
            select c from Category c
            where c.user is null or c.user.id = :userId
            order by c.type asc, c.name asc
            """)
    List<Category> findVisibleToUser(Integer userId);

    @Query("""
            select c from Category c
            where c.id = :categoryId and (c.user is null or c.user.id = :userId)
            """)
    Optional<Category> findVisibleById(Integer categoryId, Integer userId);

    Optional<Category> findByIdAndUserId(Integer categoryId, Integer userId);

    boolean existsByUserIsNullAndNameIgnoreCaseAndType(String name, TransactionType type);
}
