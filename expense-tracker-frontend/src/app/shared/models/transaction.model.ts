import { TransactionType } from './category.model';

export interface Transaction {
  id: number;
  categoryId: number;
  categoryName: string;
  categoryColor: string;
  recurringId: number | null;
  amount: number;
  type: TransactionType;
  description: string | null;
  transactionDate: string;
}

export interface TransactionRequest {
  categoryId: number;
  amount: number;
  type: TransactionType;
  description: string | null;
  transactionDate: string;
}

export interface TransactionFilters {
  fromDate?: string | null;
  toDate?: string | null;
  categoryId?: number | null;
  type?: TransactionType | null;
  page?: number;
  size?: number;
}
