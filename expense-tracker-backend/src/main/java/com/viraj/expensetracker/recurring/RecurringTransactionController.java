package com.viraj.expensetracker.recurring;

import com.viraj.expensetracker.recurring.dto.RecurringTransactionRequest;
import com.viraj.expensetracker.recurring.dto.RecurringTransactionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-transactions")
public class RecurringTransactionController {

    private final RecurringTransactionService recurringService;

    public RecurringTransactionController(RecurringTransactionService recurringService) {
        this.recurringService = recurringService;
    }

    @GetMapping
    List<RecurringTransactionResponse> findAll() {
        return recurringService.findAllForCurrentUser();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RecurringTransactionResponse create(@Valid @RequestBody RecurringTransactionRequest request) {
        return recurringService.create(request);
    }

    @PutMapping("/{recurringId}")
    RecurringTransactionResponse update(@PathVariable Integer recurringId,
                                        @Valid @RequestBody RecurringTransactionRequest request) {
        return recurringService.update(recurringId, request);
    }

    @DeleteMapping("/{recurringId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Integer recurringId) {
        recurringService.delete(recurringId);
    }
}
