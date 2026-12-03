import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useCart } from "../../context/CartContext";
import { useToast } from "../../context/ToastContext";
import { orderService } from "../../services/orderService";
import { cartService } from "../../services/cartService";
import { getErrorMessage, getFieldErrors } from "../../utils/error";
import { ORDER_TYPES } from "../../utils/format";
import Cart from "../../components/Cart";
import FormField from "../../components/FormField";

export default function CartPage() {
  const { items, totalAmount, updateQuantity, removeItem, clear } = useCart();
  const navigate = useNavigate();
  const toast = useToast();

  const [form, setForm] = useState({
    customerName: "",
    customerPhone: "",
    orderType: "TAKE_AWAY",
    deliveryAddress: "",
    note: "",
  });
  const [loading, setLoading] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState("");

  const setField = (name) => (e) => setForm((f) => ({ ...f, [name]: e.target.value }));

  // Gửi yêu cầu tạo đơn đến Order Service
  async function handleCreateOrder(e) {
    e.preventDefault();
    if (items.length === 0) {
      setError("Vui lòng chọn đồ uống!");
      return;
    }
    setError("");
    setFieldErrors({});

    const orderData = {
      customerName: form.customerName,
      customerPhone: form.customerPhone,
      orderType: form.orderType,
      deliveryAddress: form.orderType === "DELIVERY" ? form.deliveryAddress : null,
      note: form.note,
      items: cartService.toOrderItems(items),
    };

    try {
      setLoading(true);
      const order = await orderService.create(orderData);
      cartService.rememberOrder(order.id);
      clear();
      toast.success("Đặt hàng thành công!");
      navigate(`/order-success/${order.id}`);
    } catch (err) {
      setFieldErrors(getFieldErrors(err));
      setError(getErrorMessage(err, "Không thể đặt hàng!"));
    } finally {
      setLoading(false);
    }
  }

  if (items.length === 0) {
    return (
      <div className="container section">
        <div className="state-box big">
          <div className="empty-icon">🛒</div>
          <h2>Giỏ hàng đang trống</h2>
          <p>Hãy chọn vài món trà sữa thật ngon nhé!</p>
          <Link to="/menu" className="btn btn-primary">
            Xem thực đơn
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container section">
      <h1 className="page-title">Giỏ hàng</h1>
      <div className="checkout">
        <div className="card">
          <Cart items={items} totalAmount={totalAmount} onChangeQuantity={updateQuantity} onRemove={removeItem} />
        </div>

        <form className="card checkout-form" onSubmit={handleCreateOrder} noValidate>
          <h3>Thông tin đặt hàng</h3>

          <FormField label="Họ tên" required error={fieldErrors.customerName}>
            <input className="input" value={form.customerName} onChange={setField("customerName")} placeholder="Nguyễn Văn A" />
          </FormField>

          <FormField label="Số điện thoại" error={fieldErrors.customerPhone}>
            <input className="input" value={form.customerPhone} onChange={setField("customerPhone")} placeholder="0901234567" />
          </FormField>

          <FormField label="Hình thức nhận" required error={fieldErrors.orderType}>
            <div className="chips">
              {Object.entries(ORDER_TYPES).map(([value, label]) => (
                <button
                  type="button"
                  key={value}
                  className={`chip chip-btn ${form.orderType === value ? "on" : ""}`}
                  onClick={() => setForm((f) => ({ ...f, orderType: value }))}
                >
                  {label}
                </button>
              ))}
            </div>
          </FormField>

          {form.orderType === "DELIVERY" && (
            <FormField label="Địa chỉ giao hàng" required error={fieldErrors.deliveryAddress}>
              <input
                className="input"
                value={form.deliveryAddress}
                onChange={setField("deliveryAddress")}
                placeholder="Số nhà, đường, phường, quận"
              />
            </FormField>
          )}

          <FormField label="Ghi chú cho quán" error={fieldErrors.note}>
            <textarea className="input" rows={2} value={form.note} onChange={setField("note")} />
          </FormField>

          {error && <div className="alert alert-error">{error}</div>}

          <button type="submit" className="btn btn-primary btn-lg btn-block" disabled={loading}>
            {loading ? "Đang gửi đơn..." : "Đặt hàng"}
          </button>
          <p className="muted small center">Thanh toán tiền mặt khi nhận đồ uống.</p>
        </form>
      </div>
    </div>
  );
}
