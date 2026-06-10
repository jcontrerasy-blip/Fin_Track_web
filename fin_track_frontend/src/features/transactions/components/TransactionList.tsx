import { Skeleton } from "@/components/ui/Skeleton";
import { EmptyState } from "@/components/feedback/EmptyState";
import { ErrorMessage } from "@/components/feedback/ErrorMessage";
import { TransactionItem } from "./TransactionItem";
import { useNavigate } from "react-router-dom";
import type { Transaction } from "../types/transaction.types";

type TransactionListProps = {
  transactions: Transaction[];
  isLoading: boolean;
  error: unknown;
  onRetry?: () => void;
};

export function TransactionList({
  transactions,
  isLoading,
  error,
  onRetry,
}: TransactionListProps) {
  const navigate = useNavigate();

  if (isLoading) {
    return (
      <div className="flex flex-col gap-3">
        {Array.from({ length: 5 }).map((_, i) => (
          <Skeleton key={i} className="h-14 w-full" />
        ))}
      </div>
    );
  }

  if (error) {
    return (
      <ErrorMessage
        message="No se pudieron cargar las transacciones."
        onRetry={onRetry}
      />
    );
  }

  if (transactions.length === 0) {
    return (
      <EmptyState
        title="Sin transacciones"
        description="No hay transacciones registradas para este período."
        actionLabel="Nueva transacción"
        onAction={() => navigate("/transactions/new")}
      />
    );
  }

  return (
    <div className="bg-white rounded-xl border border-gray-200">
      {transactions.map((t) => (
        <TransactionItem key={t.id} transaction={t} />
      ))}
    </div>
  );
}