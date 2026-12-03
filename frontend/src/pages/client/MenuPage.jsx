import { useMemo, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { menuItemService } from "../../services/menuItemService";
import { toppingService } from "../../services/toppingService";
import { useFetch } from "../../hooks/useFetch";
import { useCart } from "../../context/CartContext";
import { useToast } from "../../context/ToastContext";
import MenuItemCard from "../../components/MenuItemCard";
import MenuItemModal from "../../components/MenuItemModal";
import { EmptyBox, ErrorBox, Loading } from "../../components/Loading";

export default function MenuPage() {
  const [params, setParams] = useSearchParams();
  const categoryId = params.get("category") ? Number(params.get("category")) : null;

  const [keyword, setKeyword] = useState("");
  const [sort, setSort] = useState("default");
  const [selected, setSelected] = useState(null);

  const { addItem } = useCart();
  const toast = useToast();

  const categories = useFetch(() => categoryService.getAll());
  const items = useFetch(() => menuItemService.getAll());
  const toppings = useFetch(() => toppingService.getAll({ available: true }));

  const visible = useMemo(() => {
    let list = items.data || [];
    if (categoryId) list = list.filter((i) => i.categoryId === categoryId);
    const kw = keyword.trim().toLowerCase();
    if (kw) list = list.filter((i) => i.name.toLowerCase().includes(kw));
    if (sort === "asc") list = [...list].sort((a, b) => a.price - b.price);
    if (sort === "desc") list = [...list].sort((a, b) => b.price - a.price);
    return list;
  }, [items.data, categoryId, keyword, sort]);

  const selectCategory = (id) => {
    if (id) setParams({ category: String(id) });
    else setParams({});
  };

  const handleAdd = (line) => {
    addItem(line);
    toast.success(`Đã thêm ${line.quantity} × ${line.name} vào giỏ hàng`);
    setSelected(null);
  };

  return (
    <div className="container section">
      <h1 className="page-title">Thực đơn</h1>

      <div className="toolbar">
        <div className="chips">
          <button type="button" className={`chip chip-btn ${!categoryId ? "on" : ""}`} onClick={() => selectCategory(null)}>
            Tất cả
          </button>
          {(categories.data || []).map((c) => (
            <button
              type="button"
              key={c.id}
              className={`chip chip-btn ${categoryId === c.id ? "on" : ""}`}
              onClick={() => selectCategory(c.id)}
            >
              {c.name}
            </button>
          ))}
        </div>
        <div className="toolbar-right">
          <input
            className="input"
            placeholder="🔍 Tìm đồ uống..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
          />
          <select className="input" value={sort} onChange={(e) => setSort(e.target.value)}>
            <option value="default">Mặc định</option>
            <option value="asc">Giá tăng dần</option>
            <option value="desc">Giá giảm dần</option>
          </select>
        </div>
      </div>

      {items.loading && <Loading text="Đang tải thực đơn..." />}
      {items.error && <ErrorBox message={items.error} onRetry={items.reload} />}
      {items.data && visible.length === 0 && <EmptyBox text="Không có đồ uống phù hợp." />}
      {items.data && visible.length > 0 && (
        <div className="menu-grid">
          {visible.map((item) => (
            <MenuItemCard key={item.id} item={item} onSelect={setSelected} />
          ))}
        </div>
      )}

      {selected && (
        <MenuItemModal
          item={selected}
          toppings={toppings.data || []}
          onClose={() => setSelected(null)}
          onAdd={handleAdd}
        />
      )}
    </div>
  );
}
