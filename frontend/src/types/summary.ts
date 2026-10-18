import type { ExpenseCategory } from "../types/expense";

export interface CategorySummary {
  category: ExpenseCategory;
  totalAmount: number;
}

export interface MonthlySummary {
  year: number;
  month: number;
  totalAmount: number;
  paidAmount: number;
  pendingAmount: number;
  byCategory: CategorySummary[];
}
