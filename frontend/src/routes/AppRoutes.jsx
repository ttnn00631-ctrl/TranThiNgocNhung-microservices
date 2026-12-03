import { Link, Route, Routes } from "react-router-dom";
import ClientLayout from "../layouts/ClientLayout";
import AdminLayout from "../layouts/AdminLayout";
import HomePage from "../pages/client/HomePage";
import MenuPage from "../pages/client/MenuPage";
import CartPage from "../pages/client/CartPage";
import OrderSuccessPage from "../pages/client/OrderSuccessPage";
import OrderTrackingPage from "../pages/client/OrderTrackingPage";
import DashboardPage from "../pages/admin/DashboardPage";
import CategoriesPage from "../pages/admin/CategoriesPage";
import MenuItemsPage from "../pages/admin/MenuItemsPage";
import ToppingsPage from "../pages/admin/ToppingsPage";
import OrdersPage from "../pages/admin/OrdersPage";

function NotFoundPage() {
  return (
    <div className="state-box" style={{ margin: "80px auto" }}>
      <h2>404</h2>
      <p>Không tìm thấy trang bạn yêu cầu.</p>
      <Link to="/" className="btn btn-primary">
        Về trang chủ
      </Link>
    </div>
  );
}

export default function AppRoutes() {
  return (
    <Routes>
      {/* Giao diện khách hàng */}
      <Route element={<ClientLayout />}>
        <Route index element={<HomePage />} />
        <Route path="menu" element={<MenuPage />} />
        <Route path="cart" element={<CartPage />} />
        <Route path="order-success/:id" element={<OrderSuccessPage />} />
        <Route path="track" element={<OrderTrackingPage />} />
        <Route path="track/:id" element={<OrderTrackingPage />} />
      </Route>

      {/* Giao diện quản trị */}
      <Route path="admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="categories" element={<CategoriesPage />} />
        <Route path="menu-items" element={<MenuItemsPage />} />
        <Route path="toppings" element={<ToppingsPage />} />
        <Route path="orders" element={<OrdersPage />} />
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
