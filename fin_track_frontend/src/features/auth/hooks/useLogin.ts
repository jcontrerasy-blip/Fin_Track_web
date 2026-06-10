import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "react-router-dom";
import { authService } from "../api/auth.service";
import { storage } from "@/lib/storage";
import { getErrorMessage } from "@/utils/errorHandler";
import type { LoginRequest } from "../types/auth.types";

export function useLogin() {
  const navigate = useNavigate();

  return useMutation({
    mutationFn: (payload: LoginRequest) => authService.login(payload),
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