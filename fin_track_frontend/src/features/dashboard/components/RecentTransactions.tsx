import { useNavigate } from "react-router-dom";
import { Card } from "@/components/ui/Card";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { formatCurrency, formatDate } from "@/utils/formatters";
import type { Transaction } from "@/features/transactions/types/transaction.types";

type RecentTransactionsProps = {
  transactions: Transaction[];
  isLoading: boolean;
};

export function RecentTransactions({
  transactions,
  isLoading,
}: RecentTransactionsProps) {
  const navigate = useNavigate();
  const recent = transactions.slice(0, 5);

  return (
    <Card>
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-sm font-semibold text-gray-900">
          Transacciones recientes
        </h2>
        <Button
          variant="ghost"
          size="sm"
          onClick={() => navigate("/transactions")}
        >
          Ver todas
        </Button>
      </div>

      {isLoading ? (
        <div className="flex flex-col gap-3">
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-10 w-full" />
          ))}
        </div>
      ) : recent.length === 0 ? (
        <p className="text-sm text-gray-500 text-center py-8">
          No hay transacciones este mes.
        </p>
      ) : (
        <div className="flex flex-col">
          {recent.map((t) => (
            <div
              key={t.id}
              className="flex items-center justify-between py-2.5 border-b border-gray-100 last:border-0"
            >
              <div className="flex items-center gap-2">
                <Badge
                  label={t.type === "INCOME" ? "Ingreso" : "Gasto"}
                  variant={t.type === "INCOME" ? "success" : "error"}
                />
                <div className="flex flex-col">
                  <span className="text-sm text-gray-800">
                    {t.category.name}
                  </span>
                  <span className="text-xs text-gray-400">
                    {formatDate(t.date)}
                  </span>
                </div>
              </div>
              <span
                className={`text-sm font-semibold tabular-nums ${
                  t.type === "INCOME" ? "text-success" : "text-error"
                }`}
              >
                {t.type === "INCOME" ? "+" : "-"}
                {formatCurrency(t.amount)}
              </span>
            </div>
          ))}
        </div>
      )}
    </Card>
  );
}