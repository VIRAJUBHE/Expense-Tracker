package com.viraj.expensetracker.recurring;

import com.viraj.expensetracker.category.Category;
import com.viraj.expensetracker.category.CategoryService;
import com.viraj.expensetracker.common.exception.BadRequestException;
import com.viraj.expensetracker.common.exception.ResourceNotFoundException;
import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.recurring.dto.RecurringTransactionRequest;
import com.viraj.expensetracker.recurring.dto.RecurringTransactionResponse;
import com.viraj.expensetracker.transaction.Transaction;
import com.viraj.expensetracker.transaction.TransactionRepository;
import com.viraj.expensetracker.user.CurrentUserService;
import com.viraj.expensetracker.user.User;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RecurringTransactionService {

    private final RecurringTransactionRepository recurringRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final CurrentUserService currentUserService;

    public RecurringTransactionService(RecurringTransactionRepository recurringRepository,
                                       TransactionRepository transactionRepository,
                                       CategoryService categoryService,
                                       CurrentUserService currentUserService) {
        this.recurringRepository = recurringRepository;
        this.transactionRepository = transactionRepository;
        this.categoryService = categoryService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<RecurringTransactionResponse> findAllForCurrentUser() {
        User user = currentUserService.getCurrentUser();
        return recurringRepository.findByUserIdOrderByNextRunDateAsc(user.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional
    public RecurringTransactionResponse create(RecurringTransactionRequest request) {
        User user = currentUserService.getCurrentUser();
        Category category = validateCategory(request.categoryId(), request.type(), user.getId());
        RecurringTransaction recurring = new RecurringTransaction(
                user,
                category,
                request.amount(),
                request.type(),
                request.frequency(),
                request.nextRunDate(),
                request.active(),
                normalizeDescription(request.description())
        );
        return toResponse(recurringRepository.save(recurring));
    }

    @Transactional
    public RecurringTransactionResponse update(Integer recurringId, RecurringTransactionRequest request) {
        User user = currentUserService.getCurrentUser();
        RecurringTransaction recurring = recurringRepository.findByIdAndUserId(recurringId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recurring transaction not found"));
        Category category = validateCategory(request.categoryId(), request.type(), user.getId());
        recurring.setCategory(category);
        recurring.setAmount(request.amount());
        recurring.setType(request.type());
        recurring.setFrequency(request.frequency());
        recurring.setNextRunDate(request.nextRunDate());
        recurring.setActive(request.active());
        recurring.setDescription(normalizeDescription(request.description()));
        return toResponse(recurring);
    }

    @Transactional
    public void delete(Integer recurringId) {
        User user = currentUserService.getCurrentUser();
        RecurringTransaction recurring = recurringRepository.findByIdAndUserId(recurringId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recurring transaction not found"));
        recurringRepository.delete(recurring);
    }

    @Scheduled(cron = "0 15 0 * * *")
    @Transactional
    public void generateDueTransactions() {
        generateDueTransactions(LocalDate.now());
    }

    @Transactional
    public int generateDueTransactions(LocalDate today) {
        List<RecurringTransaction> dueRules = recurringRepository.findByActiveTrueAndNextRunDateLessThanEqual(today);
        int generated = 0;
        for (RecurringTransaction rule : dueRules) {
            while (!rule.getNextRunDate().isAfter(today)) {
                transactionRepository.save(new Transaction(
                        rule.getUser(),
                        rule.getCategory(),
                        rule.getId(),
                        rule.getAmount(),
                        rule.getType(),
                        rule.getDescription(),
                        rule.getNextRunDate()
                ));
                rule.setNextRunDate(nextDate(rule.getNextRunDate(), rule.getFrequency()));
                generated++;
            }
        }
        return generated;
    }

    LocalDate nextDate(LocalDate currentDate, RecurringFrequency frequency) {
        return switch (frequency) {
            case DAILY -> currentDate.plusDays(1);
            case WEEKLY -> currentDate.plusWeeks(1);
            case MONTHLY -> currentDate.plusMonths(1);
        };
    }

    private Category validateCategory(Integer categoryId, TransactionType type, Integer userId) {
        Category category = categoryService.getVisibleCategory(categoryId, userId);
        if (category.getType() != type) {
            throw new BadRequestException("Recurring transaction type must match the selected category type");
        }
        return category;
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }

    private RecurringTransactionResponse toResponse(RecurringTransaction recurring) {
        Category category = recurring.getCategory();
        return new RecurringTransactionResponse(
                recurring.getId(),
                category.getId(),
                category.getName(),
                category.getColor(),
                recurring.getAmount(),
                recurring.getType(),
                recurring.getFrequency(),
                recurring.getNextRunDate(),
                recurring.isActive(),
                recurring.getDescription()
        );
    }
}
