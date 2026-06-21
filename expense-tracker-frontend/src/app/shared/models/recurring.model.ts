import { TransactionType } from './category.model';

export type RecurringFrequency = 'DAILY' | 'WEEKLY' | 'MONTHLY';

export interface RecurringTransaction {
  id: number;
  categoryId: number;
  categoryName: string;
  categoryColor: string;
  amount: number;
  type: TransactionType;
  frequency: RecurringFrequency;
  nextRunDate: string;
  active: boolean;
  description: string | null;
}

export interface RecurringTransactionRequest {
  categoryId: number;
  amount: number;
  type: TransactionType;
  frequency: RecurringFrequency;
  nextRunDate: string;
  active: boolean;
  description: string | null;
}
