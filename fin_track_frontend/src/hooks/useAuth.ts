import { storage } from "@/lib/storage";
import type { AuthUser } from "@/features/auth/types/auth.types";

export function useAuth() {
  const token = storage.getToken();
  const user = storage.getUser() as AuthUser | null;

  return {
    isAuthenticated: !!token,
    user,
    token,
  };
}