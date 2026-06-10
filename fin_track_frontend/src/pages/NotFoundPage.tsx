import { useNavigate } from "react-router-dom";
import { Button } from "@/components/ui/Button";

export function NotFoundPage() {
  const navigate = useNavigate();

  return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center px-4">
      <div className="text-center">
        <p className="text-6xl font-bold text-primary mb-4">404</p>
        <h1 className="text-xl font-semibold text-gray-900 mb-2">
          Página no encontrada
        </h1>
        <p className="text-sm text-gray-500 mb-8 max-w-xs mx-auto">
          La página que buscas no existe o fue movida.
        </p>
        <Button onClick={() => navigate("/dashboard")}>
          Volver al dashboard
        </Button>
      </div>
    </div>
  );
}