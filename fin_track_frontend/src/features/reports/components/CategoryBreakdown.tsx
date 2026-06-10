import {
  BanknotesIcon,
  ComputerDesktopIcon,
  ChartBarIcon,
  GiftIcon,
  EllipsisHorizontalCircleIcon,
  ShoppingCartIcon,
  TruckIcon,
  FilmIcon,
  WifiIcon,
  QuestionMarkCircleIcon,
} from "@heroicons/react/24/outline";
import { formatCurrency } from "@/utils/formatters";
import type { CategorySummary } from "../types/report.types";

type CategoryBreakdownProps = {
  items: CategorySummary[];
};

const categoryIcons: Record<string, React.ElementType> = {
  Salario: BanknotesIcon,
  Freelance: ComputerDesktopIcon,
  Inversiones: ChartBarIcon,
  Bonificacion: GiftIcon,
  "Otros Ingresos": EllipsisHorizontalCircleIcon,
  Alimentacion: ShoppingCartIcon,
  Transporte: TruckIcon,
  Entretenimiento: FilmIcon,
  Servicios: WifiIcon,
  "Otros Gastos": EllipsisHorizontalCircleIcon,
  "Sin Clasificar": QuestionMarkCircleIcon,
};

export function CategoryBreakdown({ items }: CategoryBreakdownProps) {
  if (items.length === 0) {
    return (
      <p className="text-sm text-gray-500 text-center py-8">
        Sin datos para este período.
      </p>
    );
  }

  return (
    <div className="flex flex-col gap-3">
      {items.map((item) => {
        const isIncome = item.transactionType === "INCOME";
        const Icon = categoryIcons[item.categoryName] ?? QuestionMarkCircleIcon;

        return (
          <div
            key={item.categoryId}
            className="flex items-center justify-between py-2 border-b border-gray-100 last:border-0"
          >
            <div className="flex items-center gap-3">
              <div
                className={`flex items-center justify-center h-8 w-8 rounded-lg ${
                  isIncome
                    ? "bg-success-highlight text-success"
                    : "bg-error-highlight text-error"
                }`}
              >
                <Icon className="h-4 w-4" />
              </div>
              <div className="flex flex-col">
                <span className="text-sm font-medium text-gray-800">
                  {item.categoryName}
                </span>
                <span
                  className={`text-xs ${
                    isIncome ? "text-success" : "text-error"
                  }`}
                >
                  {isIncome ? "Ingreso" : "Gasto"}
                </span>
              </div>
            </div>

            <div className="flex items-center gap-3">
              {item.percentage != null && (
                <span className="text-xs text-gray-400">
                  {Number(item.percentage).toFixed(1)}%
                </span>
              )}
              <span
                className={`text-sm font-semibold tabular-nums ${
                  isIncome ? "text-success" : "text-error"
                }`}
              >
                {isIncome ? "+" : "-"}
                {formatCurrency(item.total ?? 0)}
              </span>
            </div>
          </div>
        );
      })}
    </div>
  );
}