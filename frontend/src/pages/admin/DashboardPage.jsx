import { Link } from "react-router-dom";
import { orderService } from "../../services/orderService";
import { menuItemService } from "../../services/menuItemService";
import { categoryService } from "../../services/categoryService";
import { toppingService } from "../../services/toppingService";
import { useFetch } from "../../hooks/useFetch";
import { ORDER_STATUS, formatDateTime, formatVND } from "../../utils/format";
import PageHeader from "../../components/PageHeader";
import StatusBadge from "../../components/StatusBadge";
import { Loading } from "../../components/Loading";

const value = (r) => (r.status === "fulfilled" ? r.value : null);

export default function DashboardPage() {
  // Gọi song song 2 Microservice; một service tắt thì phần còn lại vẫn hiển thị
  const { data, loading, reload } = useFetch(async () => {
    const [orders, items, categories, toppings] = await Promise.allSettled([
      orderService.getAll(),
      menuItemService.getAll(),
      categoryService.getAll(),
      toppingService.getAll(),
    ]);
    return {
      orders: value(orders),
      items: value(items),
      categories: value(categories),
      toppings: value(toppings),
    };
  });

  if (loading && !data) return <Loading />;

  const { orders, items, categories, toppings } = data || {};
  const today = new Date().toDateString();
  const todayOrders = (orders || []).filter((o) => new Date(o.createdAt).toDateString() === today);
  const revenue = (orders || []).filter((o) => o.status === "COMPLETED").reduce((s, o) => s + Number(o.totalAmount), 0);
  const pending = (orders || []).filter((o) => o.status === "PENDING").length;
  const maxCount = Math.max(1, ...Object.keys(ORDER_STATUS).map((k) => (orders || []).filter((o) => o.status === k).length));

  return (
    <div className="admin-page">
      <PageHeader title="Tổng quan" subtitle="Tình hình hoạt động của quán">
        <button type="button" className="btn btn-ghost" onClick={reload}>
          ↻ Làm mới
        </button>
      </PageHeader>

      {!orders && <div className="alert alert-error">Không kết nối được Order Service (cổng 8082).</div>}
      {!items && <div className="alert alert-error">Không kết nối được Menu Service (cổng 8081).</div>}

      <div className="stat-grid">
        <div className="stat">
          <span className="stat-label">Đơn hôm nay</span>
          <strong>{orders ? todayOrders.length : "—"}</strong>
        </div>
        <div className="stat stat-warn">
          <span className="stat-label">Chờ xác nhận</span>
          <strong>{orders ? pending : "—"}</strong>
        </div>
        <div className="stat stat-ok">
          <span className="stat-label">Doanh thu (đơn hoàn thành)</span>
          <strong>{orders ? formatVND(revenue) : "—"}</strong>
        </div>
        <div className="stat">
          <span className="stat-label">Đồ uống đang bán</span>
          <strong>{items ? `${items.filter((i) => i.available).length}/${items.length}` : "—"}</strong>
        </div>
        <div className="stat">
          <span className="stat-label">Loại đồ uống</span>
          <strong>{categories ? categories.length : "—"}</strong>
        </div>
        <div className="stat">
          <span className="stat-label">Topping</span>
          <strong>{toppings ? toppings.length : "—"}</strong>
        </div>
      </div>

      {orders && (
        <div className="dash-cols">
          <div className="card">
            <h3>Đơn theo trạng thái</h3>
            <ul className="bars">
              {Object.entries(ORDER_STATUS).map(([key, info]) => {
                const count = orders.filter((o) => o.status === key).length;
                return (
                  <li key={key}>
                    <span className="bar-label">{info.label}</span>
                    <span className="bar-track">
                      <span className={`bar-fill tone-${info.tone}`} style={{ width: `${(count / maxCount) * 100}%` }} />
                    </span>
                    <span className="bar-count">{count}</span>
                  </li>
                );
              })}
            </ul>
          </div>

          <div className="card">
            <div className="section-head">
              <h3>Đơn gần đây</h3>
              <Link to="/admin/orders" className="link-btn">
                Xem tất cả →
              </Link>
            </div>
            {orders.length === 0 ? (
              <p className="muted">Chưa có đơn hàng nào.</p>
            ) : (
              <table className="table table-compact">
                <tbody>
                  {orders.slice(0, 6).map((o) => (
                    <tr key={o.id}>
                      <td>
                        <strong>#{o.id}</strong>
                      </td>
                      <td>
                        {o.customerName}
                        <div className="muted small">{formatDateTime(o.createdAt)}</div>
                      </td>
                      <td className="num">{formatVND(o.totalAmount)}</td>
                      <td>
                        <StatusBadge status={o.status} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
