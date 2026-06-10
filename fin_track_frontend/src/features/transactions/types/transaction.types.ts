import type { CategoryResponse } from "@/features/categories/types/category.types";

export type TransactionType = "INCOME" | "EXPENSE";

export type Transaction = {
  id: string;
  amount: number;
  type: TransactionType;
  description?: string;
  date: string;
  category: CategoryResponse;
  createdAt: string;
  updatedAt: string;
};

export type CreateTransactionRequest = {
  amount: number;
  type: TransactionType;
  description?: string;
  date: string;
  categoryId: string;
};

export type UpdateTransactionRequest = Partial<CreateTransactionRequest>;

export type TransactionFilters = {
  year?: number;
  month?: number;
  type?: TransactionType;
  categoryId?: string;
};