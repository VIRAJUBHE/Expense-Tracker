import { AfterViewInit, Component, ElementRef, OnDestroy, ViewChild, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { Chart, ChartConfiguration, registerables } from 'chart.js';
import { AnalyticsService } from '../../core/services/analytics.service';
import { MonthlyTrend, SpendByCategory } from '../../shared/models/analytics.model';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, CurrencyPipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class DashboardComponent implements AfterViewInit, OnDestroy {
  private readonly analyticsService = inject(AnalyticsService);
  private spendChart?: Chart;
  private trendChart?: Chart;

  @ViewChild('spendChart') spendChartRef?: ElementRef<HTMLCanvasElement>;
  @ViewChild('trendChart') trendChartRef?: ElementRef<HTMLCanvasElement>;

  spendByCategory: SpendByCategory[] = [];
  trend: MonthlyTrend[] = [];
  totalIncome = 0;
  totalExpense = 0;
  currentMonthExpense = 0;

  ngAfterViewInit(): void {
    const now = new Date();
    this.analyticsService.spendByCategory(now.getMonth() + 1, now.getFullYear()).subscribe((data) => {
      this.spendByCategory = data;
      this.currentMonthExpense = data.reduce((sum, item) => sum + Number(item.total), 0);
      this.renderSpendChart(data);
    });

    this.analyticsService.monthlyTrend(6).subscribe((trend) => {
      this.trend = trend;
      this.totalIncome = trend.reduce((sum, item) => sum + Number(item.income), 0);
      this.totalExpense = trend.reduce((sum, item) => sum + Number(item.expense), 0);
      this.renderTrendChart(trend);
    });
  }

  ngOnDestroy(): void {
    this.spendChart?.destroy();
    this.trendChart?.destroy();
  }

  private renderSpendChart(data: SpendByCategory[]): void {
    const canvas = this.spendChartRef?.nativeElement;
    if (!canvas) return;
    this.spendChart?.destroy();
    const config: ChartConfiguration<'doughnut'> = {
      type: 'doughnut',
      data: {
        labels: data.map((item) => item.categoryName),
        datasets: [{
          data: data.map((item) => Number(item.total)),
          backgroundColor: data.map((item) => item.categoryColor),
          borderWidth: 0,
        }],
      },
      options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } },
    };
    this.spendChart = new Chart(canvas, config);
  }

  private renderTrendChart(trend: MonthlyTrend[]): void {
    const canvas = this.trendChartRef?.nativeElement;
    if (!canvas) return;
    this.trendChart?.destroy();
    const labels = trend.map((item) => `${item.month}/${item.year}`);
    const config: ChartConfiguration<'line'> = {
      type: 'line',
      data: {
        labels,
        datasets: [
          { label: 'Income', data: trend.map((item) => Number(item.income)), borderColor: '#15803d', backgroundColor: 'rgba(21, 128, 61, 0.14)', tension: 0.35, fill: true },
          { label: 'Expense', data: trend.map((item) => Number(item.expense)), borderColor: '#b42318', backgroundColor: 'rgba(180, 35, 24, 0.12)', tension: 0.35, fill: true },
        ],
      },
      options: { responsive: true, maintainAspectRatio: false, scales: { y: { beginAtZero: true } } },
    };
    this.trendChart = new Chart(canvas, config);
  }
}
