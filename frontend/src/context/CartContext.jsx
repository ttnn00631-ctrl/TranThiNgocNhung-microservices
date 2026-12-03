import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { cartService } from "../services/cartService";

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const [items, setItems] = useState(() => cartService.load());

  useEffect(() => {
    cartService.save(items);
  }, [items]);

  // line: { menuItemId, name, imageUrl, sizeName, toppingIds, toppingNames, note, unitPrice, quantity }
  const addItem = useCallback((line) => {
    const key = cartService.makeKey(line);
    setItems((prev) => {
      const found = prev.find((i) => i.key === key);
      if (found) {
        return prev.map((i) =>
          i.key === key ? { ...i, quantity: Math.min(50, i.quantity + line.quantity) } : i
        );
      }
      return [...prev, { ...line, key }];
    });
  }, []);

  const updateQuantity = useCallback((key, quantity) => {
    const q = Math.max(1, Math.min(50, Number(quantity) || 1));
    setItems((prev) => prev.map((i) => (i.key === key ? { ...i, quantity: q } : i)));
  }, []);

  const removeItem = useCallback((key) => {
    setItems((prev) => prev.filter((i) => i.key !== key));
  }, []);

  const clear = useCallback(() => setItems([]), []);

  const value = useMemo(
    () => ({
      items,
      addItem,
      updateQuantity,
      removeItem,
      clear,
      totalCount: items.reduce((sum, i) => sum + i.quantity, 0),
      // Tổng tiền dự kiến; Order Service sẽ tính lại theo giá hiện tại của Menu Service
      totalAmount: items.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0),
    }),
    [items, addItem, updateQuantity, removeItem, clear]
  );

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart() {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error("useCart phải được dùng bên trong CartProvider");
  return ctx;
}
