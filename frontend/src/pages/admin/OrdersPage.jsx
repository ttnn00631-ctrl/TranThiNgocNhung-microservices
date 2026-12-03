import { useEffect, useState } from "react";
import { orderService } from "../../services/orderService";
import { useFetch } from "../../hooks/useFetch";
import { useToast } from "../../context/ToastContext";
import { getErrorMessage } from "../../utils/error";
import { NEXT_STATUS, ORDER_STATUS, ORDER_TYPES, formatDateTime, formatVND } from "../../utils/format";
import PageHeader from "../../components/PageHeader";
import Modal from "../../components/Modal";
import StatusBadge from "../../components/StatusBadge";
import OrderDetail from "../../components/OrderDetail";
import { EmptyBox, ErrorBox, Loading } from "../../components/Loading";

const ACTION_LABEL = {
  CONFIRMED: "Xác nhận đơn",
  PREPARING: "Chuyển sang pha chế",
  READY: "Pha chế xong",
  COMPLETED: "Hoàn thành đơn",
  CANCELLED: "Hủy đơn",
};

export default function OrdersPage() {
  const toast = useToast();
  const { data, loading, error, reload } = useFetch(() => orderService.getAll());
  const [filter, setFilter] = useState("ALL");
  const [selected, setSelected] = useState(null);
  const [busy, setBusy] = useState(false);

  // Tự làm mới danh sách mỗi 20 giây để thấy đơn mới
  useEffect(() => {
    const timer = setInterval(reload, 20000);
    return () => clearInterval(timer);
  }, [reload]);

  const orders = data || [];
  const counts = orders.reduce((acc, o) => ({ ...acc, [o.status]: (acc[o.status] || 0) + 1 }), {});
  const visible = filter === "ALL" ? orders : orders.filter((o) => o.status === filter);

  async function changeStatus(order, status) {
    if (status === "CANCELLED" && !window.confirm(`Hủy đơn #${order.id}?`)) return;
    setBusy(true);
    try {
      const updated = await orderService.updateStatus(order.id, status);
      setSelected(updated);
      toast.success(`Đơn #${order.id}: ${ORDER_STATUS[status].label}`);
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function handleDelete(order) {
    if (!window.confirm(`Xóa vĩnh viễn đơn #${order.id}?`)) return;
    setBusy(true);
    try {
      await orderService.remove(order.id);
      toast.success("Đã xóa đơn hàng");
      setSelected(null);
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="admin-page">
      <PageHeader title="Đơn hàng" subtitle="Đơn phát sinh từ quy trình đặt hàng của khách (Order Service ↔ Menu Service)">
        <button type="button" className="btn btn-ghost" onClick={reload}>
          ↻ Làm mới
        </button>
      </PageHeader>

      <div className="chips tabs">
        <button type="button" className={`chip chip-btn ${filter === "ALL" ? "on" : ""}`} onClick={() => setFilter("ALL")}>
          Tất cả <small>{orders.length}</small>
        </button>
        {Object.entries(ORDER_STATUS).map(([key, info]) => (
          <button
            type="button"
            key={key}
            className={`chip chip-btn ${filter === key ? "on" : ""}`}
            onClick={() => setFilter(key)}
          >
            {info.label} <small>{counts[key] || 0}</small>
          </button>
        ))}
      </div>

      {loading && !data && <Loading />}
      {error && <ErrorBox message={error} onRetry={reload} />}
      {data && visible.length === 0 && <EmptyBox text="Không có đơn hàng nào." />}
      {data && visible.length > 0 && (
        <div className="card table-card">
          <table className="table">
            <thead>
              <tr>
                <th>Mã đơn</th>
                <th>Khách hàng</th>
                <th>Hình thức</th>
                <th className="num">Số món</th>
                <th className="num">Tổng tiền</th>
                <th>Trạng thái</th>
                <th>Thời gian</th>
                <th className="actions-col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {visible.map((o) => (
                <tr key={o.id}>
                  <td>
                    <strong>#{o.id}</strong>
                  </td>
                  <td>
                    {o.customerName}
                    <div className="muted small">{o.customerPhone}</div>
                  </td>
                  <td>{ORDER_TYPES[o.orderType] || o.orderType}</td>
                  <td className="num">{o.items.reduce((s, i) => s + i.quantity, 0)}</td>
                  <td className="num">{formatVND(o.totalAmount)}</td>
                  <td>
                    <StatusBadge status={o.status} />
                  </td>
                  <td className="muted small">{formatDateTime(o.createdAt)}</td>
                  <td className="actions-col">
                    <button type="button" className="link-btn" onClick={() => setSelected(o)}>
                      Xem
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selected && (
        <Modal
          wide
          title={`Đơn hàng #${selected.id}`}
          onClose={() => setSelected(null)}
          footer={
            <>
              <button type="button" className="btn btn-danger-ghost push-left" disabled={busy} onClick={() => handleDelete(selected)}>
                Xóa đơn
              </button>
              {NEXT_STATUS[selected.status].map((next) => (
                <button
                  type="button"
                  key={next}
                  disabled={busy}
                  className={next === "CANCELLED" ? "btn btn-danger-ghost" : "btn btn-primary"}
                  onClick={() => changeStatus(selected, next)}
                >
                  {ACTION_LABEL[next]}
                </button>
              ))}
            </>
          }
        >
          <OrderDetail order={selected} />
        </Modal>
      )}
    </div>
  );
}
