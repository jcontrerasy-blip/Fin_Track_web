import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { PageHeader } from "@/components/feedback/PageHeader";
import { Card } from "@/components/ui/Card";
import { Input } from "@/components/ui/Input";
import { Button } from "@/components/ui/Button";
import { Alert } from "@/components/ui/Alert";
import { useAuth } from "@/hooks/useAuth";
import { useMutation } from "@tanstack/react-query";
import { authService } from "@/features/auth/api/auth.service";
import { getErrorMessage } from "@/utils/errorHandler";
import {
  changePasswordSchema,
  type ChangePasswordFormValues,
} from "@/features/auth/types/auth.schemas";
import { useState } from "react";

export function SettingsPage() {
  const { user } = useAuth();
  const [success, setSuccess] = useState(false);

  const { mutate: changePassword, isPending, error } = useMutation({
    mutationFn: authService.changePassword,
    onSuccess: () => {
      setSuccess(true);
      reset();
    },
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ChangePasswordFormValues>({
    resolver: zodResolver(changePasswordSchema),
  });

  function onSubmit(values: ChangePasswordFormValues) {
    setSuccess(false);
    changePassword({
      currentPassword: values.currentPassword,
      newPassword: values.newPassword,
    });
  }

  return (
    <div className="flex flex-col gap-6 max-w-lg">
      <PageHeader
        title="Configuración"
        description="Administra tu perfil y seguridad."
      />

      <Card>
        <h2 className="text-sm font-semibold text-gray-900 mb-4">
          Información de la cuenta
        </h2>
        <div className="flex flex-col gap-1">
          <span className="text-xs text-gray-500">Nombre</span>
          <span className="text-sm font-medium text-gray-900">
            {user?.name ?? "—"}
          </span>
        </div>
        <div className="flex flex-col gap-1 mt-3">
          <span className="text-xs text-gray-500">Correo</span>
          <span className="text-sm font-medium text-gray-900">
            {user?.email ?? "—"}
          </span>
        </div>
      </Card>

      <Card>
        <h2 className="text-sm font-semibold text-gray-900 mb-4">
          Cambiar contraseña
        </h2>
        <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-4">
          {error && (
            <Alert message={getErrorMessage(error)} variant="error" />
          )}
          {success && (
            <Alert
              message="Contraseña actualizada correctamente."
              variant="success"
            />
          )}

          <Input
            label="Contraseña actual"
            type="password"
            placeholder="••••••••"
            error={errors.currentPassword?.message}
            {...register("currentPassword")}
          />

          <Input
            label="Nueva contraseña"
            type="password"
            placeholder="Mínimo 8 caracteres"
            hint="Debe tener al menos 8 caracteres, una mayúscula y un número."
            error={errors.newPassword?.message}
            {...register("newPassword")}
          />

          <Input
            label="Confirmar nueva contraseña"
            type="password"
            placeholder="••••••••"
            error={errors.confirmPassword?.message}
            {...register("confirmPassword")}
          />

          <Button type="submit" isLoading={isPending} className="w-full mt-2">
            Actualizar contraseña
          </Button>
        </form>
      </Card>
    </div>
  );
}