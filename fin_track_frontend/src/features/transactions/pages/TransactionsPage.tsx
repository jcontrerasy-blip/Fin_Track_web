import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "@/components/feedback/PageHeader";
import { Button } from "@/components/ui/Button";
import { TransactionList } from "../components/TransactionList";
import { TransactionFilters } from "../components/TransactionFilters";
import { useTransactionsByMonth } from "../hooks/useTransactionsByMonth";

export function TransactionsPage() {
  const navigate = useNavigate();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);

  const { data = [], isLoading, error, refetch } = useTransactionsByMonth(year, month);

  return (
    <div>
      <PageHeader
        title="Transacciones"
        description="Registra y gestiona tus ingresos y gastos."
        action={
          <Button onClick={() => navigate("/transactions/new")}>
            + Nueva transacción
          </Button>
        }
      />

      <div className="mb-4">
        <TransactionFilters
          year={year}
          month={month}
          onYearChange={setYear}
          onMonthChange={setMonth}
        />
      </div>

      <TransactionList
        transactions={data}
        isLoading={isLoading}
        error={error}
        onRetry={refetch}
      />
    </div>
  );
}