import { storage } from "@/lib/storage";
import { useNavigate } from "react-router-dom";
import { ArrowRightStartOnRectangleIcon } from "@heroicons/react/24/outline";

export function Navbar() {
  const navigate = useNavigate();
  const user = storage.getUser();

  function handleLogout() {
    storage.clear();
    navigate("/login");
  }

  return (
    <header className="h-14 border-b border-gray-200 bg-white px-6 flex items-center justify-between">
      <span className="text-sm font-medium text-gray-500">
        Bienvenido, <span className="text-gray-900">{user?.name ?? "Usuario"}</span>
      </span>
      <button
        onClick={handleLogout}
        className="flex items-center gap-1.5 text-sm text-gray-500 hover:text-error transition-colors"
      >
        <ArrowRightStartOnRectangleIcon className="h-4 w-4" />
        Cerrar sesión
      </button>
    </header>
  );
}