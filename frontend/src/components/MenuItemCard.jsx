import DrinkImage from "./DrinkImage";
import { formatVND } from "../utils/format";

export default function MenuItemCard({ item, onSelect }) {
  const soldOut = !item.available;
  return (
    <article className={`menu-card ${soldOut ? "sold-out" : ""}`}>
      <div className="menu-card-media">
        <DrinkImage src={item.imageUrl} alt={item.name} seed={item.id} />
        {soldOut && <span className="sold-out-tag">Tạm hết</span>}
      </div>
      <div className="menu-card-body">
        <span className="chip chip-sm">{item.categoryName}</span>
        <h3>{item.name}</h3>
        <p className="menu-card-desc">{item.description}</p>
        <div className="menu-card-foot">
          <strong className="price">{formatVND(item.price)}</strong>
          <button type="button" className="btn btn-primary btn-sm" disabled={soldOut} onClick={() => onSelect(item)}>
            {soldOut ? "Tạm hết" : "Chọn món"}
          </button>
        </div>
      </div>
    </article>
  );
}
