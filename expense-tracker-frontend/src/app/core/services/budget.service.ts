import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Budget, BudgetRequest, BudgetUsage } from '../../shared/models/budget.model';

const API_BASE_URL = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class BudgetService {
  private readonly http = inject(HttpClient);

  findByPeriod(month: number, year: number): Observable<Budget[]> {
    const params = new HttpParams().set('month', month).set('year', year);
    return this.http.get<Budget[]>(`${API_BASE_URL}/budgets`, { params });
  }

  usage(month: number, year: number): Observable<BudgetUsage[]> {
    const params = new HttpParams().set('month', month).set('year', year);
    return this.http.get<BudgetUsage[]>(`${API_BASE_URL}/budgets/usage`, { params });
  }

  setBudget(request: BudgetRequest): Observable<Budget> {
    return this.http.post<Budget>(`${API_BASE_URL}/budgets`, request);
  }

  delete(budgetId: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/budgets/${budgetId}`);
  }
}
