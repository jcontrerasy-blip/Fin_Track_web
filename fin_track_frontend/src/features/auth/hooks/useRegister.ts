import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "react-router-dom";
import { authService } from "../api/auth.service";
import { storage } from "@/lib/storage";
import { getErrorMessage } from "@/utils/errorHandler";
import type { RegisterRequest } from "../types/auth.types";

export function useRegister() {
  const navigate = useNavigate();

  return useMutation({
    mutationFn: (payload: RegisterRequest) => authService.register(payload),
    onSuccess: (data) => {
      storage.setToken(data.token);
      storage.setUser(data.user);
      navigate("/dashboard");
    },
    onError: (error) => {
      console.error(getErrorMessage(error));
    },
  });
}