import { NavLink } from "react-router-dom";
import { cn } from "@/utils/cn";
import {
  ChartBarIcon,
  BanknotesIcon,
  ChartPieIcon,
  Cog6ToothIcon,
} from "@heroicons/react/24/outline";

const links = [
  { to: "/dashboard", label: "Dashboard", icon: ChartBarIcon },
  { to: "/transactions", label: "Transacciones", icon: BanknotesIcon },
  { to: "/reports", label: "Reportes", icon: ChartPieIcon },
  { to: "/settings", label: "Configuración", icon: Cog6ToothIcon },
];

export function Sidebar() {
  return (
    <aside className="w-56 min-h-screen border-r border-gray-200 bg-white flex flex-col">
      <div className="h-14 flex items-center px-6 border-b border-gray-200">
        <span className="text-base font-bold text-primary">FinTrack</span>
      </div>
      <nav className="flex-1 px-3 py-4 flex flex-col gap-1">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            className={({ isActive }) =>
              cn(
                "flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors",
                isActive
                  ? "bg-primary-highlight text-primary"
                  : "text-gray-600 hover:bg-gray-100 hover:text-gray-900"
              )
            }
          >
            <link.icon className="h-4 w-4 shrink-0" />
            {link.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}