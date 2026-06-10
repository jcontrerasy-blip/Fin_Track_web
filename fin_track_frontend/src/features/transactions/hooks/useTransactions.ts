import { useQuery } from "@tanstack/react-query";
import { transactionService } from "../api/transaction.service";
import type { TransactionFilters } from "../types/transaction.types";

export function useTransactions(filters?: TransactionFilters) {
  return useQuery({
    queryKey: ["transactions", filters],
    queryFn: () => transactionService.findAll(filters),
  });
}