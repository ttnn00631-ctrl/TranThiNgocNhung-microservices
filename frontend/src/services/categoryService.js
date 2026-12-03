import { menuApi } from "./api";

export const categoryService = {
  getAll: async () => (await menuApi.get("/categories")).data,
  getById: async (id) => (await menuApi.get(`/categories/${id}`)).data,
  create: async (data) => (await menuApi.post("/categories", data)).data,
  update: async (id, data) => (await menuApi.put(`/categories/${id}`, data)).data,
  remove: async (id) => {
    await menuApi.delete(`/categories/${id}`);
  },
};
