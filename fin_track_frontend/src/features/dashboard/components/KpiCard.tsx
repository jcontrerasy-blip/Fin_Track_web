import { Card } from "@/components/ui/Card";
import { cn } from "@/utils/cn";

type KpiCardProps = {
  title: string;
  value: string;
  subtitle?: string;
  variant?: "default" | "success" | "error";
};

export function KpiCard({
  title,
  value,
  subtitle,
  variant = "default",
}: KpiCardProps) {
  const valueColors = {
    default: "text-gray-900",
    success: "text-success",
    error: "text-error",
  };

  return (
    <Card className="flex flex-col gap-1">
      <span className="text-xs font-medium text-gray-500 uppercase tracking-wide">
        {title}
      </span>
      <span className={cn("text-2xl font-bold tabular-nums", valueColors[variant])}>
        {value}
      </span>
      {subtitle && (
        <span className="text-xs text-gray-400">{subtitle}</span>
      )}
    </Card>
  );
}