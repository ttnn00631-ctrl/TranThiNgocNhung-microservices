import { Link, NavLink } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { getCurrentUser } from "../services/authService";

export default function Header() {
  const { totalCount } = useCart();
  const currentUser = getCurrentUser();
  const linkClass = ({ isActive }) => (isActive ? "nav-link active" : "nav-link");

  return (
    <header className="site-header">
      <div className="container header-inner">
        <Link to="/" className="brand">
          <span className="brand-logo">TS</span>
          <span>
            Trà Sữa <strong>Nhung</strong>
          </span>
        </Link>

        <nav className="main-nav">
          <NavLink to="/" end className={linkClass}>
            Trang chủ
          </NavLink>
          <NavLink to="/menu" className={linkClass}>
            Thực đơn
          </NavLink>
          <NavLink to="/track" className={linkClass}>
            Tra cứu đơn
          </NavLink>
        </nav>

        <div className="header-actions">
          <Link to="/admin" className="nav-link subtle">
            Quản trị ({currentUser.role})
          </Link>
          <Link to="/cart" className="cart-btn" aria-label="Giỏ hàng">
            🛒
            {totalCount > 0 && <span className="cart-count">{totalCount}</span>}
          </Link>
        </div>
      </div>
    </header>
  );
}
