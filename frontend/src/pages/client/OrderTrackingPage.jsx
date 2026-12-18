import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { orderService } from "../../services/orderService";
import { cartService } from "../../services/cartService";
import { getErrorMessage } from "../../utils/error";
import { useToast } from "../../context/ToastContext";
import { ORDER_FLOW, ORDER_STATUS } from "../../utils/format";
import OrderDetail from "../../components/OrderDetail";
import StatusBadge from "../../components/StatusBadge";
import ConfirmDialog from "../../components/ConfirmDialog";

export default function OrderTrackingPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const toast = useToast();

  const [input, setInput] = useState(id || "");
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [cancelConfirm, setCancelConfirm] = useState(false);

  const recent = cartService.getRememberedOrders();

  useEffect(() => {
    setInput(id || "");
    if (!id) {
      setOrder(null);
      setError("");
      return;
    }
    let cancelled = false;
    setLoading(true);
    setError("");
    orderService
      .getById(id)
      .then((data) => !cancelled && setOrder(data))
      .catch((err) => {
        if (!cancelled) {
          setOrder(null);
          setError(getErrorMessage(err));
        }
      })
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [id]);

  const handleSubmit = (e) => {
    e.preventDefault();
    const value = input.trim().replace("#", "");
    if (!/^\d+$/.test(value)) {
      setError("Mã đơn phải là số, ví dụ: 12");
      return;
    }
    navigate(`/track/${value}`);
  };

  // Khách chỉ được hủy khi đơn chưa vào pha chế
  const handleCancel = async () => {
    try {
      setOrder(await orderService.updateStatus(order.id, "CANCELLED"));
      setCancelConfirm(false);
      toast.success("Đã hủy đơn hàng");
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const stepIndex = order ? ORDER_FLOW.indexOf(order.status) : -1;

  return (
    <div className="container section narrow">
      <h1 className="page-title">Tra cứu đơn hàng</h1>

      <form className="search-row" onSubmit={handleSubmit}>
        <input
          className="input"
          placeholder="Nhập mã đơn, ví dụ 12"
          value={input}
          onChange={(e) => setInput(e.target.value)}
        />
        <button type="submit" className="btn btn-primary">
          Tra cứu
        </button>
      </form>

      {recent.length > 0 && (
        <div className="chips recent">
          <span className="muted small">Đơn gần đây:</span>
          {recent.map((rid) => (
            <button type="button" key={rid} className="chip chip-btn" onClick={() => navigate(`/track/${rid}`)}>
              #{rid}
            </button>
          ))}
        </div>
      )}

      {loading && <p className="muted">Đang tìm đơn hàng...</p>}
      {error && <div className="alert alert-error">{error}</div>}

      {order && (
        <div className="card">
          <div className="track-head">
            <h3>Đơn #{order.id}</h3>
            <StatusBadge status={order.status} />
          </div>

          {order.status === "CANCELLED" ? (
            <p className="alert alert-error">{ORDER_STATUS.CANCELLED.label}</p>
          ) : (
            <ol className="timeline">
              {ORDER_FLOW.map((s, idx) => (
                <li key={s} className={idx <= stepIndex ? "done" : ""}>
                  <span className="dot">{idx < stepIndex ? "✓" : idx + 1}</span>
                  {ORDER_STATUS[s].label}
                </li>
              ))}
            </ol>
          )}

          <OrderDetail order={order} />

          {(order.status === "PENDING" || order.status === "CONFIRMED") && (
            <button type="button" className="btn btn-danger-ghost" onClick={() => setCancelConfirm(true)}>
              Hủy đơn hàng
            </button>
          )}
        </div>
      )}
      <ConfirmDialog
        open={cancelConfirm}
        title="Xác nhận hủy đơn"
        message={order ? `Bạn có chắc muốn hủy đơn #${order.id}?` : ""}
        confirmText="Hủy đơn"
        danger
        onClose={() => setCancelConfirm(false)}
        onConfirm={handleCancel}
      />
    </div>
  );
}
