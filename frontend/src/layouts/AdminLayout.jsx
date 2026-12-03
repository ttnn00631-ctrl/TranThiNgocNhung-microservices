import { NavLink, Outlet, Link } from "react-router-dom";

const MENU = [
  { to: "/admin", label: "Tổng quan", icon: "📊", end: true },
  { to: "/admin/orders", label: "Đơn hàng", icon: "🧾" },
  { to: "/admin/menu-items", label: "Đồ uống", icon: "🧋" },
  { to: "/admin/categories", label: "Loại đồ uống", icon: "🗂️" },
  { to: "/admin/toppings", label: "Topping", icon: "🍡" },
];

export default function AdminLayout() {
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
              <span className="admin-link-icon">{m.icon}</span>
              {m.label}
            </NavLink>
          ))}
        </nav>
        <Link to="/" className="admin-link admin-back">
          <span className="admin-link-icon">↩</span> Về trang khách hàng
        </Link>
      </aside>

      <div className="admin-content">
        <Outlet />
      </div>
    </div>
  );
}
