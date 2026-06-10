import { api } from "@/lib/axios";
import type {
  CreateTransactionRequest,
  Transaction,
  TransactionFilters,
  UpdateTransactionRequest,
} from "../types/transaction.types";

export const transactionService = {
  findAll: async (filters?: TransactionFilters): Promise<Transaction[]> => {
    const { data } = await api.get<Transaction[]>("/transactions", {
      params: filters,
    });
    return data;
  },

  findByMonth: async (year: number, month: number): Promise<Transaction[]> => {
    const { data } = await api.get<Transaction[]>("/transactions", {
      params: { year, month },
    });
    return data;
  },

  findById: async (id: string): Promise<Transaction> => {
    const { data } = await api.get<Transaction>(`/transactions/${id}`);
    return data;
  },

  create: async (payload: CreateTransactionRequest): Promise<Transaction> => {
    const { data } = await api.post<Transaction>("/transactions", payload);
    return data;
  },

  update: async (
    id: string,
    payload: UpdateTransactionRequest
  ): Promise<Transaction> => {
    const { data } = await api.put<Transaction>(`/transactions/${id}`, payload);
    return data;
  },

  remove: async (id: string): Promise<void> => {
    await api.delete(`/transactions/${id}`);
  },
};