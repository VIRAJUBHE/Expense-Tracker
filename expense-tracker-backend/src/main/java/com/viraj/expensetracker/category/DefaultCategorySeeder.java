package com.viraj.expensetracker.category;

import com.viraj.expensetracker.common.model.TransactionType;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DefaultCategorySeeder implements ApplicationRunner {

    private final CategoryRepository categoryRepository;

    public DefaultCategorySeeder(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Category> defaults = List.of(
                new Category(null, "Food", TransactionType.EXPENSE, "#EF4444"),
                new Category(null, "Rent", TransactionType.EXPENSE, "#8B5CF6"),
                new Category(null, "Travel", TransactionType.EXPENSE, "#F97316"),
                new Category(null, "Utilities", TransactionType.EXPENSE, "#0EA5E9"),
                new Category(null, "Healthcare", TransactionType.EXPENSE, "#14B8A6"),
                new Category(null, "Shopping", TransactionType.EXPENSE, "#EC4899"),
                new Category(null, "Salary", TransactionType.INCOME, "#22C55E"),
                new Category(null, "Freelance", TransactionType.INCOME, "#84CC16"),
                new Category(null, "Interest", TransactionType.INCOME, "#06B6D4")
        );

        defaults.stream()
                .filter(category -> !categoryRepository.existsByUserIsNullAndNameIgnoreCaseAndType(category.getName(), category.getType()))
                .forEach(categoryRepository::save);
    }
}
