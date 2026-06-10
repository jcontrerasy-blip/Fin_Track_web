import { useNavigate } from "react-router-dom";
import { PageHeader } from "@/components/feedback/PageHeader";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { TransactionForm } from "../components/TransactionForm";
import { useCreateTransaction } from "../hooks/useCreateTransaction";
import type { TransactionFormValues } from "../types/transaction.schemas";

export function CreateTransactionPage() {
  const navigate = useNavigate();
  const { mutate: create, isPending, error } = useCreateTransaction();

  function handleSubmit(values: TransactionFormValues) {
    create({
      amount: values.amount,
      type: values.type,
      categoryId: values.categoryId,
      date: values.date,
      description: values.description,
    });
  }

  return (
    <div className="max-w-lg">
      <PageHeader
        title="Nueva transacción"
        description="Registra un ingreso o gasto."
        action={
          <Button variant="ghost" onClick={() => navigate("/transactions")}>
            Cancelar
          </Button>
        }
      />
      <Card>
        <TransactionForm
          onSubmit={handleSubmit}
          isLoading={isPending}
          error={error}
          submitLabel="Crear transacción"
        />
      </Card>
    </div>
  );
}