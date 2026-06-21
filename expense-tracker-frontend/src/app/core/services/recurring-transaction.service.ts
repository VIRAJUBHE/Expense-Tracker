import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RecurringTransaction, RecurringTransactionRequest } from '../../shared/models/recurring.model';

const API_BASE_URL = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class RecurringTransactionService {
  private readonly http = inject(HttpClient);

  findAll(): Observable<RecurringTransaction[]> {
    return this.http.get<RecurringTransaction[]>(`${API_BASE_URL}/recurring-transactions`);
  }

  create(request: RecurringTransactionRequest): Observable<RecurringTransaction> {
    return this.http.post<RecurringTransaction>(`${API_BASE_URL}/recurring-transactions`, request);
  }

  update(id: number, request: RecurringTransactionRequest): Observable<RecurringTransaction> {
    return this.http.put<RecurringTransaction>(`${API_BASE_URL}/recurring-transactions/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/recurring-transactions/${id}`);
  }
}
