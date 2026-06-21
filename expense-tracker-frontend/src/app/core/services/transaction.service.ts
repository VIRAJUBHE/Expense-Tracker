import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PageResponse } from '../../shared/models/page-response.model';
import { Transaction, TransactionFilters, TransactionRequest } from '../../shared/models/transaction.model';

const API_BASE_URL = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly http = inject(HttpClient);

  search(filters: TransactionFilters): Observable<PageResponse<Transaction>> {
    let params = new HttpParams()
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 10);

    if (filters.fromDate) params = params.set('fromDate', filters.fromDate);
    if (filters.toDate) params = params.set('toDate', filters.toDate);
    if (filters.categoryId) params = params.set('categoryId', filters.categoryId);
    if (filters.type) params = params.set('type', filters.type);

    return this.http.get<PageResponse<Transaction>>(`${API_BASE_URL}/transactions`, { params });
  }

  create(request: TransactionRequest): Observable<Transaction> {
    return this.http.post<Transaction>(`${API_BASE_URL}/transactions`, request);
  }

  update(transactionId: number, request: TransactionRequest): Observable<Transaction> {
    return this.http.put<Transaction>(`${API_BASE_URL}/transactions/${transactionId}`, request);
  }

  delete(transactionId: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/transactions/${transactionId}`);
  }
}
