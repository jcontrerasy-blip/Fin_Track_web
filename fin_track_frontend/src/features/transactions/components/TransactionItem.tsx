import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { formatCurrency, formatDate } from "@/utils/formatters";
import { useDeleteTransaction } from "../hooks/useDeleteTransaction";
import type { Transaction } from "../types/transaction.types";
import { useNavigate } from "react-router-dom";

type TransactionItemProps = {
  transaction: Transaction;
};

export function TransactionItem({ transaction }: TransactionItemProps) {
  const navigate = useNavigate();
  const { mutate: remove, isPending } = useDeleteTransaction();

  function handleDelete() {
    if (confirm("¿Estás seguro de eliminar esta transacción?")) {
      remove(transaction.id);
    }
  }

  return (
    <div className="flex items-center justify-between py-3 border-b border-gray-100 last:border-0">
      <div className="flex items-center gap-3">
        <div className="flex flex-col">
          <span className="text-sm font-medium text-gray-900">
            {transaction.category.name}
          </span>
          {transaction.description && (
            <span className="text-xs text-gray-500">{transaction.description}</span>
          )}
          <span className="text-xs text-gray-400">{formatDate(transaction.date)}</span>
        </div>
      </div>
      <div className="flex items-center gap-3">
        <Badge
          label={transaction.type === "INCOME" ? "Ingreso" : "Gasto"}
          variant={transaction.type === "INCOME" ? "success" : "error"}
        />
        <span
          className={`text-sm font-semibold ${
            transaction.type === "INCOME" ? "text-success" : "text-error"
          }`}
        >
          {transaction.type === "INCOME" ? "+" : "-"}
          {formatCurrency(transaction.amount)}
        </span>
        <Button
          variant="ghost"
          size="sm"
          onClick={() => navigate(`/transactions/${transaction.id}/edit`)}
        >
          Editar
        </Button>
        <Button
          variant="danger"
          size="sm"
          isLoading={isPending}
          onClick={handleDelete}
        >
          Eliminar
        </Button>
      </div>
    </div>
  );
}