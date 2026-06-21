package com.viraj.expensetracker.budget;

import com.viraj.expensetracker.budget.dto.BudgetRequest;
import com.viraj.expensetracker.budget.dto.BudgetResponse;
import com.viraj.expensetracker.budget.dto.BudgetUsageResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BudgetResponse setBudget(@Valid @RequestBody BudgetRequest request) {
        return budgetService.setBudget(request);
    }

    @GetMapping
    List<BudgetResponse> findByPeriod(@RequestParam Integer month, @RequestParam Integer year) {
        return budgetService.findByPeriod(month, year);
    }

    @GetMapping("/usage")
    List<BudgetUsageResponse> usage(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activeDate
    ) {
        LocalDate date = activeDate == null ? LocalDate.now() : activeDate;
        return budgetService.usageForPeriod(month == null ? date.getMonthValue() : month, year == null ? date.getYear() : year);
    }

    @DeleteMapping("/{budgetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Integer budgetId) {
        budgetService.delete(budgetId);
    }
}
