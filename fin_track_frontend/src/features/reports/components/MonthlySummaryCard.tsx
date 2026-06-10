import { Card } from "@/components/ui/Card";
import { formatCurrency } from "@/utils/formatters";
import type { MonthlySummary } from "../types/report.types";

type MonthlySummaryCardProps = {
  summary: MonthlySummary;
};

export function MonthlySummaryCard({ summary }: MonthlySummaryCardProps) {
  return (
    <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
      <Card className="flex flex-col gap-1">
        <span className="text-xs font-medium text-gray-500 uppercase tracking-wide">
          Ingresos
        </span>
        <span className="text-xl font-bold text-success">
          {formatCurrency(summary.totalIncome)}
        </span>
      </Card>

      <Card className="flex flex-col gap-1">
        <span className="text-xs font-medium text-gray-500 uppercase tracking-wide">
          Gastos
        </span>
        <span className="text-xl font-bold text-error">
          {formatCurrency(summary.totalExpense)}
        </span>
      </Card>

      <Card className="flex flex-col gap-1">
        <span className="text-xs font-medium text-gray-500 uppercase tracking-wide">
          Balance
        </span>
        <span
          className={`text-xl font-bold ${
            summary.balance >= 0 ? "text-success" : "text-error"
          }`}
        >
          {formatCurrency(summary.balance)}
        </span>
      </Card>
    </div>
  );
}