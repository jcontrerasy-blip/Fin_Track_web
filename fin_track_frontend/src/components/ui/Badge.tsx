import { cn } from "@/utils/cn";

type BadgeProps = {
  label: string;
  variant?: "success" | "error" | "warning" | "primary" | "neutral";
};

export function Badge({ label, variant = "neutral" }: BadgeProps) {
  const variants = {
    success: "bg-success-highlight text-success",
    error: "bg-error-highlight text-error",
    warning: "bg-warning-highlight text-warning",
    primary: "bg-primary-highlight text-primary",
    neutral: "bg-gray-100 text-gray-600",
  };

  return (
    <span className={cn("inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium", variants[variant])}>
      {label}
    </span>
  );
}