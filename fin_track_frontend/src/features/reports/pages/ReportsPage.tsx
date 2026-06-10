import { useState } from "react";
import { PageHeader } from "@/components/feedback/PageHeader";
import { Card } from "@/components/ui/Card";
import { Spinner } from "@/components/ui/Spinner";
import { TransactionFilters } from "@/features/transactions/components/TransactionFilters";
import { MonthlySummaryCard } from "../components/MonthlySummaryCard";
import { CategoryBreakdown } from "../components/CategoryBreakdown";
import { useMonthlySummary } from "../hooks/useMonthlySummary";
import { useCategoryReport } from "../hooks/useCategoryReport";

export function ReportsPage() {
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);

  const {
    data: summary,
    isLoading: loadingSummary,
  } = useMonthlySummary(year, month);

  const {
    data: categories = [],
    isLoading: loadingCategories,
  } = useCategoryReport(year, month);

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title="Reportes"
        description="Resumen financiero por período."
        action={
          <TransactionFilters
            year={year}
            month={month}
            onYearChange={setYear}
            onMonthChange={setMonth}
          />
        }
      />

      {loadingSummary ? (
        <div className="flex justify-center py-8">
          <Spinner />
        </div>
      ) : summary ? (
        <MonthlySummaryCard summary={summary} />
      ) : null}

      <Card>
        <h2 className="text-sm font-semibold text-gray-900 mb-4">
          Desglose por categoría
        </h2>
        {loadingCategories ? (
          <div className="flex justify-center py-8">
            <Spinner />
          </div>
        ) : (
          <CategoryBreakdown items={categories} />
        )}
      </Card>
    </div>
  );
}