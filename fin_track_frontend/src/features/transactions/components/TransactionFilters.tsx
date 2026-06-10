import { Select } from "@/components/ui/Select";

type TransactionFiltersProps = {
  year: number;
  month: number;
  onYearChange: (year: number) => void;
  onMonthChange: (month: number) => void;
};

const currentYear = new Date().getFullYear();

const yearOptions = [currentYear - 1, currentYear, currentYear + 1].map(
  (y) => ({ value: String(y), label: String(y) })
);

const monthOptions = [
  { value: "1", label: "Enero" },
  { value: "2", label: "Febrero" },
  { value: "3", label: "Marzo" },
  { value: "4", label: "Abril" },
  { value: "5", label: "Mayo" },
  { value: "6", label: "Junio" },
  { value: "7", label: "Julio" },
  { value: "8", label: "Agosto" },
  { value: "9", label: "Septiembre" },
  { value: "10", label: "Octubre" },
  { value: "11", label: "Noviembre" },
  { value: "12", label: "Diciembre" },
];

export function TransactionFilters({
  year,
  month,
  onYearChange,
  onMonthChange,
}: TransactionFiltersProps) {
  return (
    <div className="flex items-center gap-3">
      <Select
        options={yearOptions}
        value={String(year)}
        onChange={(e) => onYearChange(Number(e.target.value))}
        className="w-28"
      />
      <Select
        options={monthOptions}
        value={String(month)}
        onChange={(e) => onMonthChange(Number(e.target.value))}
        className="w-36"
      />
    </div>
  );
}