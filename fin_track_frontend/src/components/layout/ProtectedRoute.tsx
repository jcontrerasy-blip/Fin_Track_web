import { Navigate, Outlet } from "react-router-dom";
import { storage } from "@/lib/storage";

export function ProtectedRoute() {
  const token = storage.getToken();

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet />;
}