export interface BudgetRequest {
  categoryId: number;
  monthlyLimit: number;
  month: number;
  year: number;
}

export interface Budget {
  id: number;
  categoryId: number;
  categoryName: string;
  categoryColor: string;
  monthlyLimit: number;
  month: number;
  year: number;
}

export interface BudgetUsage {
  budgetId: number;
  categoryId: number;
  categoryName: string;
  categoryColor: string;
  monthlyLimit: number;
  spent: number;
  remaining: number;
  percentageUsed: number;
  month: number;
  year: number;
}
