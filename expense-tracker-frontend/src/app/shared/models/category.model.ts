export type TransactionType = 'INCOME' | 'EXPENSE';

export interface Category {
  id: number;
  userId: number | null;
  name: string;
  type: TransactionType;
  color: string;
  global: boolean;
}

export interface CategoryRequest {
  name: string;
  type: TransactionType;
  color: string;
}
