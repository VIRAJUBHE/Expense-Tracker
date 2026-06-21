export interface SpendByCategory {
  categoryId: number;
  categoryName: string;
  categoryColor: string;
  total: number;
}

export interface MonthlyTrend {
  year: number;
  month: number;
  income: number;
  expense: number;
}
