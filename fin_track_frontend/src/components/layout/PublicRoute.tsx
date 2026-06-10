import { Navigate, Outlet } from "react-router-dom";
import { storage } from "@/lib/storage";

export function PublicRoute() {
  const token = storage.getToken();

  if (token) {
    return <Navigate to="/dashboard" replace />;
  }

  return <Outlet />;
}