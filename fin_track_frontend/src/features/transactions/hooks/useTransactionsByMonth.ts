import { useQuery } from "@tanstack/react-query";
import { transactionService } from "../api/transaction.service";

export function useTransactionsByMonth(year: number, month: number) {
  return useQuery({
    queryKey: ["transactions", year, month],
    queryFn: () => transactionService.findByMonth(year, month),
    enabled: !!year && !!month,
  });
}