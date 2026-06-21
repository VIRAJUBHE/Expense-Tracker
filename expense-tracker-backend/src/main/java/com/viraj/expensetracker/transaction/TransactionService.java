package com.viraj.expensetracker.transaction;

import com.viraj.expensetracker.category.Category;
import com.viraj.expensetracker.category.CategoryService;
import com.viraj.expensetracker.common.exception.BadRequestException;
import com.viraj.expensetracker.common.exception.ResourceNotFoundException;
import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.transaction.dto.TransactionRequest;
import com.viraj.expensetracker.transaction.dto.TransactionResponse;
import com.viraj.expensetracker.user.CurrentUserService;
import com.viraj.expensetracker.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final CurrentUserService currentUserService;

    public TransactionService(TransactionRepository transactionRepository, CategoryService categoryService,
                              CurrentUserService currentUserService) {
        this.transactionRepository = transactionRepository;
        this.categoryService = categoryService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> search(LocalDate fromDate, LocalDate toDate, Integer categoryId,
                                            TransactionType type, Pageable pageable) {
        User user = currentUserService.getCurrentUser();
        return transactionRepository.search(user.getId(), fromDate, toDate, categoryId, type, pageable).map(this::toResponse);
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        User user = currentUserService.getCurrentUser();
        Category category = validateCategory(request.categoryId(), request.type(), user.getId());
        Transaction transaction = new Transaction(
                user,
                category,
                null,
                request.amount(),
                request.type(),
                normalizeDescription(request.description()),
                request.transactionDate()
        );
        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(Integer transactionId, TransactionRequest request) {
        User user = currentUserService.getCurrentUser();
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        Category category = validateCategory(request.categoryId(), request.type(), user.getId());
        transaction.setCategory(category);
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setDescription(normalizeDescription(request.description()));
        transaction.setTransactionDate(request.transactionDate());
        return toResponse(transaction);
    }

    @Transactional
    public void delete(Integer transactionId) {
        User user = currentUserService.getCurrentUser();
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        transactionRepository.delete(transaction);
    }

    private Category validateCategory(Integer categoryId, TransactionType type, Integer userId) {
        Category category = categoryService.getVisibleCategory(categoryId, userId);
        if (category.getType() != type) {
            throw new BadRequestException("Transaction type must match the selected category type");
        }
        return category;
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }

    private TransactionResponse toResponse(Transaction transaction) {
        Category category = transaction.getCategory();
        return new TransactionResponse(
                transaction.getId(),
                category.getId(),
                category.getName(),
                category.getColor(),
                transaction.getRecurringId(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getDescription(),
                transaction.getTransactionDate()
        );
    }
}
