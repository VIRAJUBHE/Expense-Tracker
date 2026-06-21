import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { BudgetService } from '../../core/services/budget.service';
import { CategoryService } from '../../core/services/category.service';
import { BudgetUsage } from '../../shared/models/budget.model';
import { Category } from '../../shared/models/category.model';

@Component({
  selector: 'app-budgets',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CurrencyPipe],
  templateUrl: './budgets.html',
  styleUrl: './budgets.scss',
})
export class BudgetsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly budgetService = inject(BudgetService);
  private readonly categoryService = inject(CategoryService);

  readonly expenseCategories = signal<Category[]>([]);
  usages: BudgetUsage[] = [];
  errorMessage = '';

  readonly periodForm = this.fb.nonNullable.group({
    month: [new Date().getMonth() + 1, [Validators.required, Validators.min(1), Validators.max(12)]],
    year: [new Date().getFullYear(), [Validators.required, Validators.min(2000), Validators.max(2100)]],
  });

  readonly form = this.fb.nonNullable.group({
    categoryId: [0, [Validators.required, Validators.min(1)]],
    monthlyLimit: [0, [Validators.required, Validators.min(0.01)]],
  });

  ngOnInit(): void {
    this.categoryService.findAll().subscribe((categories) => {
      this.expenseCategories.set(categories.filter((category) => category.type === 'EXPENSE'));
    });
    this.loadUsage();
  }

  loadUsage(): void {
    const period = this.periodForm.getRawValue();
    this.budgetService.usage(period.month, period.year).subscribe({
      next: (usages) => this.usages = usages,
      error: () => this.errorMessage = 'Unable to load budget usage.',
    });
  }

  submit(): void {
    if (this.form.invalid || this.periodForm.invalid) {
      this.form.markAllAsTouched();
      this.periodForm.markAllAsTouched();
      return;
    }

    this.budgetService.setBudget({ ...this.form.getRawValue(), ...this.periodForm.getRawValue() }).subscribe({
      next: () => {
        this.form.reset({ categoryId: 0, monthlyLimit: 0 });
        this.loadUsage();
      },
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to save budget.',
    });
  }

  delete(usage: BudgetUsage): void {
    this.budgetService.delete(usage.budgetId).subscribe({
      next: () => this.loadUsage(),
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to delete budget.',
    });
  }

  progressWidth(usage: BudgetUsage): string {
    return `${Math.min(Number(usage.percentageUsed), 100)}%`;
  }
}
