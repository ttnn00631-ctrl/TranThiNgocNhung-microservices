import { menuApi } from "./api";

export const toppingService = {
  getAll: async (params = {}) => (await menuApi.get("/toppings", { params })).data,
  getById: async (id) => (await menuApi.get(`/toppings/${id}`)).data,
  create: async (data) => (await menuApi.post("/toppings", data)).data,
  update: async (id, data) => (await menuApi.put(`/toppings/${id}`, data)).data,
  remove: async (id) => {
    await menuApi.delete(`/toppings/${id}`);
  },
};
