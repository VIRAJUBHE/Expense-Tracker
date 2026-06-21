import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { MonthlyTrend, SpendByCategory } from '../../shared/models/analytics.model';

const API_BASE_URL = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly http = inject(HttpClient);

  spendByCategory(month: number, year: number): Observable<SpendByCategory[]> {
    const params = new HttpParams().set('month', month).set('year', year);
    return this.http.get<SpendByCategory[]>(`${API_BASE_URL}/analytics/spend-by-category`, { params });
  }

  monthlyTrend(months = 6): Observable<MonthlyTrend[]> {
    const params = new HttpParams().set('months', months);
    return this.http.get<MonthlyTrend[]>(`${API_BASE_URL}/analytics/monthly-trend`, { params });
  }
}
