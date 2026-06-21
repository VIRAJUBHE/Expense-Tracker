import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoryService } from '../../core/services/category.service';
import { TransactionService } from '../../core/services/transaction.service';
import { Category, TransactionType } from '../../shared/models/category.model';
import { PageResponse } from '../../shared/models/page-response.model';
import { Transaction } from '../../shared/models/transaction.model';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CurrencyPipe, DatePipe],
  templateUrl: './transactions.html',
  styleUrl: './transactions.scss',
})
export class TransactionsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly categoryService = inject(CategoryService);
  private readonly transactionService = inject(TransactionService);

  readonly typeOptions: TransactionType[] = ['EXPENSE', 'INCOME'];
  readonly categories = signal<Category[]>([]);
  readonly selectedType = signal<TransactionType>('EXPENSE');
  readonly filteredCategories = computed(() => this.categories().filter((category) => category.type === this.selectedType()));

  readonly form = this.fb.nonNullable.group({
    categoryId: [0, [Validators.required, Validators.min(1)]],
    amount: [0, [Validators.required, Validators.min(0.01)]],
    type: ['EXPENSE' as TransactionType, [Validators.required]],
    description: [''],
    transactionDate: [new Date().toISOString().slice(0, 10), [Validators.required]],
  });

  readonly filters = this.fb.group({
    fromDate: [''],
    toDate: [''],
    categoryId: [null as number | null],
    type: [null as TransactionType | null],
  });

  page: PageResponse<Transaction> | null = null;
  editingId: number | null = null;
  errorMessage = '';

  ngOnInit(): void {
    this.form.controls.type.valueChanges.subscribe((type) => {
      this.selectedType.set(type);
      this.form.controls.categoryId.setValue(0);
    });
    this.categoryService.findAll().subscribe((categories) => this.categories.set(categories));
    this.loadTransactions();
  }

  loadTransactions(page = 0): void {
    const filters = this.filters.getRawValue();
    this.transactionService.search({ ...filters, page, size: 10 }).subscribe({
      next: (response) => this.page = response,
      error: () => this.errorMessage = 'Unable to load transactions.',
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const request = {
      ...raw,
      description: raw.description?.trim() || null,
    };
    const action = this.editingId
      ? this.transactionService.update(this.editingId, request)
      : this.transactionService.create(request);

    action.subscribe({
      next: () => {
        this.resetForm();
        this.loadTransactions(this.page?.number ?? 0);
      },
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to save transaction.',
    });
  }

  edit(transaction: Transaction): void {
    this.editingId = transaction.id;
    this.selectedType.set(transaction.type);
    this.form.patchValue({
      categoryId: transaction.categoryId,
      amount: transaction.amount,
      type: transaction.type,
      description: transaction.description ?? '',
      transactionDate: transaction.transactionDate,
    });
  }

  delete(transaction: Transaction): void {
    this.transactionService.delete(transaction.id).subscribe({
      next: () => this.loadTransactions(this.page?.number ?? 0),
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to delete transaction.',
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
      description: '',
      transactionDate: new Date().toISOString().slice(0, 10),
    });
  }
}
