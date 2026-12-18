import { NavLink, Outlet, Link } from "react-router-dom";
import { getCurrentUser } from "../services/authService";

const MENU = [
  { to: "/admin", label: "Tổng quan", end: true },
  { to: "/admin/orders", label: "Đơn hàng" },
  { to: "/admin/menu-items", label: "Đồ uống" },
  { to: "/admin/categories", label: "Loại đồ uống" },
  { to: "/admin/toppings", label: "Topping" },
];

export default function AdminLayout() {
  const currentUser = getCurrentUser();
  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <Link to="/admin" className="admin-brand">
          <span>🧋</span> Nhung Admin
        </Link>
        <nav>
          {MENU.map((m) => (
            <NavLink
              key={m.to}
              to={m.to}
              end={m.end}
              className={({ isActive }) => (isActive ? "admin-link active" : "admin-link")}
            >
              {m.label}
            </NavLink>
          ))}
        </nav>
        <div className="admin-link" style={{ marginTop: "auto", cursor: "default" }}>
          {currentUser.fullName} ({currentUser.role})
        </div>
        <Link to="/" className="admin-link admin-back">
          Về trang khách hàng
        </Link>
      </aside>

      <div className="admin-content">
        <Outlet />
      </div>
    </div>
  );
}
