import { useNavigate, useParams } from "react-router-dom";
import { PageHeader } from "@/components/feedback/PageHeader";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Spinner } from "@/components/ui/Spinner";
import { ErrorMessage } from "@/components/feedback/ErrorMessage";
import { TransactionForm } from "../components/TransactionForm";
import { useUpdateTransaction } from "../hooks/useUpdateTransaction";
import { useTransactions } from "../hooks/useTransactions";
import type { TransactionFormValues } from "../types/transaction.schemas";

export function EditTransactionPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const { data: transactions = [], isLoading, error } = useTransactions();
  const transaction = transactions.find((t) => t.id === id);

  const {
    mutate: update,
    isPending,
    error: updateError,
  } = useUpdateTransaction(id!);

  function handleSubmit(values: TransactionFormValues) {
    update({
      amount: values.amount,
      type: values.type,
      categoryId: values.categoryId,
      date: values.date,
      description: values.description,
    });
  }

  if (isLoading) {
    return (
      <div className="flex justify-center py-16">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error || !transaction) {
    return (
      <ErrorMessage
        message="No se encontró la transacción."
        onRetry={() => navigate("/transactions")}
      />
    );
  }

  return (
    <div className="max-w-lg">
      <PageHeader
        title="Editar transacción"
        description="Modifica los datos de esta transacción."
        action={
          <Button variant="ghost" onClick={() => navigate("/transactions")}>
            Cancelar
          </Button>
        }
      />
      <Card>
        <TransactionForm
          defaultValues={{
            amount: transaction.amount,
            type: transaction.type,
            categoryId: transaction.category.id,
            date: transaction.date.split("T")[0],
            description: transaction.description,
          }}
          onSubmit={handleSubmit}
          isLoading={isPending}
          error={updateError}
          submitLabel="Guardar cambios"
        />
      </Card>
    </div>
  );
}