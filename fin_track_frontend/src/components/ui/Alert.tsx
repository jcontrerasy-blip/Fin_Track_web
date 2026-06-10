import { cn } from "@/utils/cn";

type AlertProps = {
  message: string;
  variant?: "error" | "success" | "warning" | "info";
};

export function Alert({ message, variant = "info" }: AlertProps) {
  const variants = {
    error: "bg-error-highlight text-error border-error/20",
    success: "bg-success-highlight text-success border-success/20",
    warning: "bg-warning-highlight text-warning border-warning/20",
    info: "bg-primary-highlight text-primary border-primary/20",
  };

  return (
    <div className={cn("rounded-lg border px-4 py-3 text-sm", variants[variant])}>
      {message}
    </div>
  );
}