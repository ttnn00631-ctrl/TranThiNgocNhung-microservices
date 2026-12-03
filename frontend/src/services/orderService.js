import { orderApi } from "./api";

export const orderService = {
  getAll: async (status) =>
    (await orderApi.get("/orders", { params: status ? { status } : {} })).data,
  getById: async (id) => (await orderApi.get(`/orders/${id}`)).data,
  // Quy trình đặt hàng: Order Service sẽ gọi Menu Service để kiểm tra món và lấy giá
  create: async (data) => (await orderApi.post("/orders", data)).data,
  update: async (id, data) => (await orderApi.put(`/orders/${id}`, data)).data,
  updateStatus: async (id, status) =>
    (await orderApi.patch(`/orders/${id}/status`, { status })).data,
  remove: async (id) => {
    await orderApi.delete(`/orders/${id}`);
  },
};
