import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link } from "react-router-dom";
import { AuthCard } from "../components/AuthCard";
import { Input } from "@/components/ui/Input";
import { Button } from "@/components/ui/Button";
import { Alert } from "@/components/ui/Alert";
import { useRegister } from "../hooks/useRegister";
import { registerSchema, type RegisterFormValues } from "../types/auth.schemas";
import { getErrorMessage } from "@/utils/errorHandler";

export function RegisterPage() {
  const { mutate: register_, isPending, error } = useRegister();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<RegisterFormValues>({
    resolver: zodResolver(registerSchema),
  });

  function onSubmit(values: RegisterFormValues) {
    register_(values);
  }

  return (
    <AuthCard
      title="Crear cuenta"
      subtitle="Empieza a controlar tus finanzas"
    >
      <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-4">
        {error && <Alert message={getErrorMessage(error)} variant="error" />}

        <Input
          label="Nombre completo"
          type="text"
          placeholder="Juan Pérez"
          error={errors.name?.message}
          {...register("name")}
        />

        <Input
          label="Correo electrónico"
          type="email"
          placeholder="tu@correo.com"
          error={errors.email?.message}
          {...register("email")}
        />

        <Input
          label="Contraseña"
          type="password"
          placeholder="Mínimo 8 caracteres"
          error={errors.password?.message}
          hint="Debe tener al menos 8 caracteres, una mayúscula y un número."
          {...register("password")}
        />

        <Button type="submit" isLoading={isPending} className="w-full mt-2">
          Crear cuenta
        </Button>

        <p className="text-center text-sm text-gray-500">
          ¿Ya tienes cuenta?{" "}
          <Link to="/login" className="text-primary hover:underline font-medium">
            Inicia sesión
          </Link>
        </p>
      </form>
    </AuthCard>
  );
}