import { useNavigate } from "react-router-dom";
import { storage } from "@/lib/storage";
import { queryClient } from "@/app/queryClient";

export function useLogout() {
  const navigate = useNavigate();

  function logout() {
    storage.clear();
    queryClient.clear();
    navigate("/login");
  }

  return { logout };
}