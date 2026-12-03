import { useMemo, useState } from "react";
import Modal from "./Modal";
import DrinkImage from "./DrinkImage";
import { formatVND } from "../utils/format";

const SUGAR = ["Đường 0%", "Đường 30%", "Đường 50%", "Đường 70%", "Đường 100%"];
const ICE = ["Không đá", "Ít đá", "Đá vừa", "Nhiều đá"];

// Chọn size, mức đường, mức đá, topping, số lượng rồi thêm vào giỏ hàng
export default function MenuItemModal({ item, toppings, onClose, onAdd }) {
  const sizes = item.sizes || [];
  const [sizeName, setSizeName] = useState(sizes[0]?.sizeName || "");
  const [sugar, setSugar] = useState("Đường 70%");
  const [ice, setIce] = useState("Đá vừa");
  const [toppingIds, setToppingIds] = useState([]);
  const [note, setNote] = useState("");
  const [quantity, setQuantity] = useState(1);

  const size = sizes.find((s) => s.sizeName === sizeName);
  const chosenToppings = toppings.filter((t) => toppingIds.includes(t.id));

  const unitPrice = useMemo(
    () =>
      Number(item.price) +
      Number(size?.extraPrice || 0) +
      chosenToppings.reduce((sum, t) => sum + Number(t.price), 0),
    [item.price, size, chosenToppings]
  );

  const toggleTopping = (id) =>
    setToppingIds((ids) => (ids.includes(id) ? ids.filter((x) => x !== id) : [...ids, id]));

  const handleAdd = () => {
    onAdd({
      menuItemId: item.id,
      name: item.name,
      imageUrl: item.imageUrl,
      sizeName: sizeName || null,
      toppingIds,
      toppingNames: chosenToppings.map((t) => t.name),
      note: [sugar, ice, note.trim()].filter(Boolean).join(", "),
      unitPrice,
      quantity,
    });
  };

  return (
    <Modal
      title={item.name}
      onClose={onClose}
      footer={
        <>
          <div className="qty">
            <button type="button" onClick={() => setQuantity((q) => Math.max(1, q - 1))} aria-label="Giảm">
              −
            </button>
            <span>{quantity}</span>
            <button type="button" onClick={() => setQuantity((q) => Math.min(50, q + 1))} aria-label="Tăng">
              +
            </button>
          </div>
          <button type="button" className="btn btn-primary btn-grow" onClick={handleAdd}>
            Thêm vào giỏ · {formatVND(unitPrice * quantity)}
          </button>
        </>
      }
    >
      <div className="detail-top">
        <DrinkImage src={item.imageUrl} alt={item.name} seed={item.id} className="detail-img" />
        <div>
          <span className="chip chip-sm">{item.categoryName}</span>
          <p className="muted">{item.description}</p>
          <strong className="price">{formatVND(item.price)}</strong>
        </div>
      </div>

      {sizes.length > 0 && (
        <section className="opt-group">
          <h4>Size</h4>
          <div className="chips">
            {sizes.map((s) => (
              <button
                type="button"
                key={s.id}
                className={`chip chip-btn ${sizeName === s.sizeName ? "on" : ""}`}
                onClick={() => setSizeName(s.sizeName)}
              >
                {s.sizeName}
                {Number(s.extraPrice) > 0 && <small> +{formatVND(s.extraPrice)}</small>}
              </button>
            ))}
          </div>
        </section>
      )}

      <section className="opt-group">
        <h4>Mức đường</h4>
        <div className="chips">
          {SUGAR.map((s) => (
            <button type="button" key={s} className={`chip chip-btn ${sugar === s ? "on" : ""}`} onClick={() => setSugar(s)}>
              {s.replace("Đường ", "")}
            </button>
          ))}
        </div>
      </section>

      <section className="opt-group">
        <h4>Mức đá</h4>
        <div className="chips">
          {ICE.map((s) => (
            <button type="button" key={s} className={`chip chip-btn ${ice === s ? "on" : ""}`} onClick={() => setIce(s)}>
              {s}
            </button>
          ))}
        </div>
      </section>

      {toppings.length > 0 && (
        <section className="opt-group">
          <h4>Topping</h4>
          <div className="chips">
            {toppings.map((t) => (
              <button
                type="button"
                key={t.id}
                className={`chip chip-btn ${toppingIds.includes(t.id) ? "on" : ""}`}
                onClick={() => toggleTopping(t.id)}
              >
                {t.name}
                <small> +{formatVND(t.price)}</small>
              </button>
            ))}
          </div>
        </section>
      )}

      <section className="opt-group">
        <h4>Ghi chú</h4>
        <input
          className="input"
          maxLength={120}
          placeholder="Ví dụ: ít ngọt, ít sữa..."
          value={note}
          onChange={(e) => setNote(e.target.value)}
        />
      </section>
    </Modal>
  );
}
