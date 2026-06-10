import { Alert } from "@/components/ui/Alert";

type ErrorMessageProps = {
  message: string;
  onRetry?: () => void;
};

export function ErrorMessage({ message, onRetry }: ErrorMessageProps) {
  return (
    <div className="flex flex-col items-center gap-3">
      <Alert message={message} variant="error" />
      {onRetry && (
        <button
          onClick={onRetry}
          className="text-sm text-primary hover:underline transition-colors"
        >
          Intentar de nuevo
        </button>
      )}
    </div>
  );
}