import { z } from "zod";

export const transactionSchema = z.object({
  amount: z
    .number({ invalid_type_error: "El monto debe ser un número." })
    .positive("El monto debe ser mayor a 0.")
    .max(999_999_999, "El monto es demasiado alto."),
  type: z.enum(["INCOME", "EXPENSE"], {
    required_error: "El tipo es obligatorio.",
  }),
  categoryId: z
    .string()
    .min(1, "La categoría es obligatoria."),
  date: z
    .string()
    .min(1, "La fecha es obligatoria.")
    .refine((val) => {
      const selected = new Date(val);
      const today = new Date();
      today.setHours(23, 59, 59, 999);
      return selected <= today;
    }, "La fecha no puede ser futura."),
  description: z
    .string()
    .max(255, "La descripción no puede superar 255 caracteres.")
    .optional(),
});

export type TransactionFormValues = z.infer<typeof transactionSchema>;