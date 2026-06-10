import axios from "axios";
import type { ApiErrorResponse } from "@/types/api.types";

export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as ApiErrorResponse;
    return data?.message ?? "Ocurrió un error en la solicitud.";
  }
  return "Ocurrió un error inesperado.";
}

export function getFieldErrors(
  error: unknown
): Record<string, string> | null {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data;
    if (data?.errors && typeof data.errors === "object") {
      return data.errors as Record<string, string>;
    }
  }
  return null;
}