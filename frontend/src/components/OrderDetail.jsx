import { ORDER_TYPES, formatDateTime, formatVND } from "../utils/format";
import StatusBadge from "./StatusBadge";

// Thông tin chi tiết một đơn hàng (dùng ở trang khách hàng và trang quản trị)
export default function OrderDetail({ order }) {
  return (
    <div className="order-detail">
      <dl className="info-grid">
        <div>
          <dt>Khách hàng</dt>
          <dd>
            {order.customerName}
            {order.customerPhone && <span className="muted"> · {order.customerPhone}</span>}
          </dd>
        </div>
        <div>
          <dt>Hình thức nhận</dt>
          <dd>{ORDER_TYPES[order.orderType] || order.orderType}</dd>
        </div>
        {order.deliveryAddress && (
          <div>
            <dt>Địa chỉ giao</dt>
            <dd>{order.deliveryAddress}</dd>
          </div>
        )}
        <div>
          <dt>Thời gian đặt</dt>
          <dd>{formatDateTime(order.createdAt)}</dd>
        </div>
        <div>
          <dt>Trạng thái</dt>
          <dd>
            <StatusBadge status={order.status} />
          </dd>
        </div>
        {order.note && (
          <div>
            <dt>Ghi chú</dt>
            <dd>{order.note}</dd>
          </div>
        )}
      </dl>

      <table className="table table-compact">
        <thead>
          <tr>
            <th>Đồ uống</th>
            <th className="num">SL</th>
            <th className="num">Đơn giá</th>
            <th className="num">Thành tiền</th>
          </tr>
        </thead>
        <tbody>
          {order.items.map((i) => (
            <tr key={i.id}>
              <td>
                <strong>{i.itemName}</strong>
                <div className="muted small">
                  {[i.sizeName && `Size ${i.sizeName}`, i.toppings && `+ ${i.toppings}`, i.note].filter(Boolean).join(" · ")}
                </div>
              </td>
              <td className="num">{i.quantity}</td>
              <td className="num">{formatVND(i.unitPrice)}</td>
              <td className="num">{formatVND(i.subtotal)}</td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <td colSpan={3} className="num">
              <strong>Tổng cộng</strong>
            </td>
            <td className="num total">{formatVND(order.totalAmount)}</td>
          </tr>
        </tfoot>
      </table>
    </div>
  );
}
