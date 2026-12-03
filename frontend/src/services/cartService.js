// Giỏ hàng của khách được giữ ở trình duyệt (localStorage) cho tới khi bấm "Đặt hàng".
// Khi đặt hàng, các dòng này được gửi lên Order Service (POST /api/orders).

const CART_KEY = "milktea.cart.v1";
const ORDERS_KEY = "milktea.orders.v1";

function read(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function write(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // trình duyệt chặn lưu trữ -> bỏ qua, giỏ hàng vẫn hoạt động trong phiên hiện tại
  }
}

export const cartService = {
  load: () => read(CART_KEY, []),
  save: (items) => write(CART_KEY, items),
  clear: () => write(CART_KEY, []),

  // Hai dòng giống nhau hoàn toàn (món, size, topping, ghi chú) sẽ được gộp số lượng
  makeKey: (line) =>
    [
      line.menuItemId,
      line.sizeName || "",
      [...(line.toppingIds || [])].sort((a, b) => a - b).join("+"),
      line.note || "",
    ].join("|"),

  // Chuyển giỏ hàng thành danh sách món gửi lên Order Service
  toOrderItems: (items) =>
    items.map((i) => ({
      menuItemId: i.menuItemId,
      quantity: Number(i.quantity),
      sizeName: i.sizeName || null,
      toppingIds: i.toppingIds || [],
      note: i.note || null,
    })),

  // Nhớ các mã đơn đã đặt để khách tra cứu lại
  rememberOrder: (id) => {
    const ids = read(ORDERS_KEY, []).filter((x) => x !== id);
    ids.unshift(id);
    write(ORDERS_KEY, ids.slice(0, 10));
  },
  getRememberedOrders: () => read(ORDERS_KEY, []),
};
