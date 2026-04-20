import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "@/features/auth/AuthContext";
import { Button } from "./Button";

export function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  if (!user) return <Outlet />;

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  const navClass = ({ isActive }: { isActive: boolean }) =>
    `rounded-md px-3 py-1.5 text-sm font-medium transition ${
      isActive
        ? "bg-brand-600 text-white shadow-sm"
        : "text-slate-700 hover:bg-slate-100"
    }`;

  return (
    <div className="flex min-h-full flex-col">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-6 py-3">
          <Link to="/projects" className="text-base font-semibold text-slate-900">
            PM-Prototyp
          </Link>
          <nav className="flex items-center gap-2">
            <NavLink to="/projects" className={navClass}>
              Projekte
            </NavLink>
            {user.role === "ADMIN" && (
              <NavLink to="/users" className={navClass}>
                Nutzerverwaltung
              </NavLink>
            )}
          </nav>
          <div className="flex items-center gap-3">
            <div className="text-right text-xs">
              <div className="font-medium text-slate-800">
                {user.firstName} {user.lastName}
              </div>
              <div className="text-slate-500">{roleLabel(user.role)}</div>
            </div>
            <Button variant="secondary" onClick={handleLogout}>
              Abmelden
            </Button>
          </div>
        </div>
      </header>
      <main className="mx-auto w-full max-w-6xl flex-1 px-6 py-8">
        <Outlet />
      </main>
    </div>
  );
}

function roleLabel(role: string): string {
  switch (role) {
    case "ADMIN":
      return "Administrator";
    case "PROJECT_LEAD":
      return "Projektleitung";
    case "EMPLOYEE":
      return "Mitarbeiter";
    default:
      return role;
  }
}
