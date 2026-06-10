import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Input } from "@/components/ui/Input";
import { Select } from "@/components/ui/Select";
import { Textarea } from "@/components/ui/Textarea";
import { Button } from "@/components/ui/Button";
import { Alert } from "@/components/ui/Alert";
import { useCategories } from "@/features/categories/hooks/useCategories";
import { getErrorMessage } from "@/utils/errorHandler";
import {
  transactionSchema,
  type TransactionFormValues,
} from "../types/transaction.schemas";
import type { Transaction } from "../types/transaction.types";

type TransactionFormProps = {
  defaultValues?: Partial<TransactionFormValues>;
  onSubmit: (values: TransactionFormValues) => void;
  isLoading: boolean;
  error: unknown;
  submitLabel?: string;
};

const typeOptions = [
  { value: "INCOME", label: "Ingreso" },
  { value: "EXPENSE", label: "Gasto" },
];

export function TransactionForm({
  defaultValues,
  onSubmit,
  isLoading,
  error,
  submitLabel = "Guardar",
}: TransactionFormProps) {
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm<TransactionFormValues>({
    resolver: zodResolver(transactionSchema),
    defaultValues: {
      type: "EXPENSE",
      date: new Date().toISOString().split("T")[0],
      ...defaultValues,
    },
  });

  const selectedType = watch("type");
  const { data: categories } = useCategories(selectedType);

  const categoryOptions = categories.map((c) => ({
    value: c.id,
    label: c.name,
  }));

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-4">
      {error && <Alert message={getErrorMessage(error)} variant="error" />}

      <Select
        label="Tipo"
        options={typeOptions}
        error={errors.type?.message}
        {...register("type")}
      />

      <Select
        label="Categoría"
        options={categoryOptions}
        placeholder="Selecciona una categoría"
        error={errors.categoryId?.message}
        {...register("categoryId")}
      />

      <Input
        label="Monto"
        type="number"
        placeholder="0"
        error={errors.amount?.message}
        {...register("amount", { valueAsNumber: true })}
      />

      <Input
        label="Fecha"
        type="date"
        error={errors.date?.message}
        {...register("date")}
      />

      <Textarea
        label="Descripción (opcional)"
        placeholder="Ej: Pago de servicios"
        error={errors.description?.message}
        {...register("description")}
      />

      <Button type="submit" isLoading={isLoading} className="w-full mt-2">
        {submitLabel}
      </Button>
    </form>
  );
}