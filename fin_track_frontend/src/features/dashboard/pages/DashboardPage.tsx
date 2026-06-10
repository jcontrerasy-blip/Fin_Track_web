import { PageHeader } from "@/components/feedback/PageHeader";
import { Spinner } from "@/components/ui/Spinner";
import { KpiCard } from "../components/KpiCard";
import { RecentTransactions } from "../components/RecentTransactions";
import { useMonthlySummary } from "@/features/reports/hooks/useMonthlySummary";
import { useTransactionsByMonth } from "@/features/transactions/hooks/useTransactionsByMonth";
import { formatCurrency, formatMonth } from "@/utils/formatters";
import { useAuth } from "@/hooks/useAuth";

export function DashboardPage() {
  const { user } = useAuth();
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth() + 1;

  const { data: summary, isLoading: loadingSummary } = useMonthlySummary(
    year,
    month
  );

  const { data: transactions = [], isLoading: loadingTransactions } =
    useTransactionsByMonth(year, month);

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title={`Hola, ${user?.name ?? "Usuario"}`}
        description={`Resumen de ${formatMonth(year, month)}`}
      />

      {loadingSummary ? (
        <div className="flex justify-center py-8">
          <Spinner />
        </div>
      ) : summary ? (
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <KpiCard
            title="Ingresos del mes"
            value={formatCurrency(summary.totalIncome)}
            variant="success"
          />
          <KpiCard
            title="Gastos del mes"
            value={formatCurrency(summary.totalExpense)}
            variant="error"
          />
          <KpiCard
            title="Balance"
            value={formatCurrency(summary.balance)}
            variant={summary.balance >= 0 ? "success" : "error"}
            subtitle={summary.balance >= 0 ? "Vas bien" : "Revisa tus gastos"}
          />
        </div>
      ) : null}

      <RecentTransactions
        transactions={transactions}
        isLoading={loadingTransactions}
      />
    </div>
  );
}