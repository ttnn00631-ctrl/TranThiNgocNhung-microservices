import DrinkImage from "./DrinkImage";
import { formatVND } from "../utils/format";

// Danh sách đồ uống đã chọn, tổng tiền dự kiến
export default function Cart({ items, totalAmount, onChangeQuantity, onRemove }) {
  return (
    <div className="cart">
      <ul className="cart-list">
        {items.map((i) => (
          <li key={i.key} className="cart-line">
            <DrinkImage src={i.imageUrl} alt={i.name} seed={i.menuItemId} className="cart-thumb" />
            <div className="cart-info">
              <strong>{i.name}</strong>
              <p className="muted">
                {[i.sizeName && `Size ${i.sizeName}`, i.toppingNames?.length ? `+ ${i.toppingNames.join(", ")}` : null, i.note]
                  .filter(Boolean)
                  .join(" · ")}
              </p>
              <span className="price-sm">{formatVND(i.unitPrice)} / ly</span>
            </div>
            <div className="cart-side">
              <div className="qty qty-sm">
                <button type="button" onClick={() => onChangeQuantity(i.key, i.quantity - 1)} aria-label="Giảm">
                  −
                </button>
                <span>{i.quantity}</span>
                <button type="button" onClick={() => onChangeQuantity(i.key, i.quantity + 1)} aria-label="Tăng">
                  +
                </button>
              </div>
              <strong>{formatVND(i.unitPrice * i.quantity)}</strong>
              <button type="button" className="link-btn danger" onClick={() => onRemove(i.key)}>
                Xóa
              </button>
            </div>
          </li>
        ))}
      </ul>
      <div className="cart-total">
        <span>Tổng tiền dự kiến</span>
        <strong>{formatVND(totalAmount)}</strong>
      </div>
    </div>
  );
}
