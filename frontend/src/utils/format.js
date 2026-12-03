export const formatVND = (value) =>
  new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(Number(value) || 0);

export const formatDateTime = (iso) => (iso ? new Date(iso).toLocaleString("vi-VN") : "");

export const ORDER_STATUS = {
  PENDING: { label: "Chờ xác nhận", tone: "warn" },
  CONFIRMED: { label: "Đã xác nhận", tone: "info" },
  PREPARING: { label: "Đang pha chế", tone: "brand" },
  READY: { label: "Sẵn sàng", tone: "ok" },
  COMPLETED: { label: "Hoàn thành", tone: "done" },
  CANCELLED: { label: "Đã hủy", tone: "bad" },
};

// Luồng xử lý của đơn hàng (khớp với OrderStatus.canChangeTo ở Order Service)
export const ORDER_FLOW = ["PENDING", "CONFIRMED", "PREPARING", "READY", "COMPLETED"];

export const NEXT_STATUS = {
  PENDING: ["CONFIRMED", "CANCELLED"],
  CONFIRMED: ["PREPARING", "CANCELLED"],
  PREPARING: ["READY"],
  READY: ["COMPLETED"],
  COMPLETED: [],
  CANCELLED: [],
};

export const ORDER_TYPES = {
  DINE_IN: "Uống tại quán",
  TAKE_AWAY: "Mang đi",
  DELIVERY: "Giao tận nơi",
};
