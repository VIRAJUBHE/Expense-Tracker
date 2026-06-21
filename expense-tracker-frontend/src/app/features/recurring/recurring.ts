import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoryService } from '../../core/services/category.service';
import { RecurringTransactionService } from '../../core/services/recurring-transaction.service';
import { Category, TransactionType } from '../../shared/models/category.model';
import { RecurringFrequency, RecurringTransaction } from '../../shared/models/recurring.model';

@Component({
  selector: 'app-recurring-transactions',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CurrencyPipe, DatePipe],
  templateUrl: './recurring.html',
  styleUrl: './recurring.scss',
})
export class RecurringTransactionsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly categoryService = inject(CategoryService);
  private readonly recurringService = inject(RecurringTransactionService);

  readonly typeOptions: TransactionType[] = ['EXPENSE', 'INCOME'];
  readonly frequencyOptions: RecurringFrequency[] = ['DAILY', 'WEEKLY', 'MONTHLY'];
  readonly categories = signal<Category[]>([]);
  readonly selectedType = signal<TransactionType>('EXPENSE');
  readonly filteredCategories = computed(() => this.categories().filter((category) => category.type === this.selectedType()));

  rules: RecurringTransaction[] = [];
  editingId: number | null = null;
  errorMessage = '';

  readonly form = this.fb.nonNullable.group({
    categoryId: [0, [Validators.required, Validators.min(1)]],
    amount: [0, [Validators.required, Validators.min(0.01)]],
    type: ['EXPENSE' as TransactionType, [Validators.required]],
    frequency: ['MONTHLY' as RecurringFrequency, [Validators.required]],
    nextRunDate: [new Date().toISOString().slice(0, 10), [Validators.required]],
    active: [true],
    description: [''],
  });

  ngOnInit(): void {
    this.form.controls.type.valueChanges.subscribe((type) => {
      this.selectedType.set(type);
      this.form.controls.categoryId.setValue(0);
    });
    this.categoryService.findAll().subscribe((categories) => this.categories.set(categories));
    this.loadRules();
  }

  loadRules(): void {
    this.recurringService.findAll().subscribe({
      next: (rules) => this.rules = rules,
      error: () => this.errorMessage = 'Unable to load recurring rules.',
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const request = { ...raw, description: raw.description?.trim() || null };
    const action = this.editingId
      ? this.recurringService.update(this.editingId, request)
      : this.recurringService.create(request);

    action.subscribe({
      next: () => {
        this.resetForm();
        this.loadRules();
      },
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to save recurring rule.',
    });
  }

  edit(rule: RecurringTransaction): void {
    this.editingId = rule.id;
    this.selectedType.set(rule.type);
    this.form.patchValue({
      categoryId: rule.categoryId,
      amount: rule.amount,
      type: rule.type,
      frequency: rule.frequency,
      nextRunDate: rule.nextRunDate,
      active: rule.active,
      description: rule.description ?? '',
    });
  }

  delete(rule: RecurringTransaction): void {
    this.recurringService.delete(rule.id).subscribe({
      next: () => this.loadRules(),
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to delete recurring rule.',
    });
  }

  resetForm(): void {
    this.editingId = null;
    this.errorMessage = '';
    this.selectedType.set('EXPENSE');
    this.form.reset({
      categoryId: 0,
      amount: 0,
      type: 'EXPENSE',
      frequency: 'MONTHLY',
      nextRunDate: new Date().toISOString().slice(0, 10),
      active: true,
      description: '',
    });
  }
}
