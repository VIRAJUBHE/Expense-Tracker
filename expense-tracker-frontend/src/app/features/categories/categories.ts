import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoryService } from '../../core/services/category.service';
import { Category, TransactionType } from '../../shared/models/category.model';

@Component({
  selector: 'app-categories',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './categories.html',
  styleUrl: './categories.scss',
})
export class CategoriesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly categoryService = inject(CategoryService);

  readonly typeOptions: TransactionType[] = ['EXPENSE', 'INCOME'];
  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(80)]],
    type: ['EXPENSE' as TransactionType, [Validators.required]],
    color: ['#0F766E', [Validators.required, Validators.pattern(/^#[0-9A-Fa-f]{6}$/)]],
  });

  categories: Category[] = [];
  editingId: number | null = null;
  loading = false;
  errorMessage = '';

  ngOnInit(): void {
    this.loadCategories();
  }

  loadCategories(): void {
    this.loading = true;
    this.categoryService.findAll().subscribe({
      next: (categories) => {
        this.categories = categories;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load categories.';
        this.loading = false;
      },
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const request = this.form.getRawValue();
    const action = this.editingId
      ? this.categoryService.update(this.editingId, request)
      : this.categoryService.create(request);

    action.subscribe({
      next: () => {
        this.resetForm();
        this.loadCategories();
      },
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to save category.',
    });
  }

  edit(category: Category): void {
    if (category.global) {
      return;
    }
    this.editingId = category.id;
    this.form.patchValue({ name: category.name, type: category.type, color: category.color });
  }

  delete(category: Category): void {
    if (category.global) {
      return;
    }
    this.categoryService.delete(category.id).subscribe({
      next: () => this.loadCategories(),
      error: (error) => this.errorMessage = error.error?.message ?? 'Unable to delete category.',
    });
  }

  resetForm(): void {
    this.editingId = null;
    this.errorMessage = '';
    this.form.reset({ name: '', type: 'EXPENSE', color: '#0F766E' });
  }
}
