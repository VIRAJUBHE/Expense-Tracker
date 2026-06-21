import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Category, CategoryRequest } from '../../shared/models/category.model';

const API_BASE_URL = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class CategoryService {
  private readonly http = inject(HttpClient);

  findAll(): Observable<Category[]> {
    return this.http.get<Category[]>(`${API_BASE_URL}/categories`);
  }

  create(request: CategoryRequest): Observable<Category> {
    return this.http.post<Category>(`${API_BASE_URL}/categories`, request);
  }

  update(categoryId: number, request: CategoryRequest): Observable<Category> {
    return this.http.put<Category>(`${API_BASE_URL}/categories/${categoryId}`, request);
  }

  delete(categoryId: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/categories/${categoryId}`);
  }
}
