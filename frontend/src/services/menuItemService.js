import { menuApi } from "./api";

export const menuItemService = {
  // params: { categoryId, keyword, available }
  getAll: async (params = {}) => (await menuApi.get("/menu-items", { params })).data,
  getById: async (id) => (await menuApi.get(`/menu-items/${id}`)).data,
  create: async (data) => (await menuApi.post("/menu-items", data)).data,
  update: async (id, data) => (await menuApi.put(`/menu-items/${id}`, data)).data,
  remove: async (id) => {
    await menuApi.delete(`/menu-items/${id}`);
  },

  // ---- size ----
  getSizes: async (id) => (await menuApi.get(`/menu-items/${id}/sizes`)).data,
  addSize: async (id, data) => (await menuApi.post(`/menu-items/${id}/sizes`, data)).data,
  updateSize: async (id, sizeId, data) =>
    (await menuApi.put(`/menu-items/${id}/sizes/${sizeId}`, data)).data,
  removeSize: async (id, sizeId) => {
    await menuApi.delete(`/menu-items/${id}/sizes/${sizeId}`);
  },

  // ---- ảnh ----
  getImages: async (id) => (await menuApi.get(`/menu-items/${id}/images`)).data,
  addImage: async (id, data) => (await menuApi.post(`/menu-items/${id}/images`, data)).data,
  updateImage: async (id, imageId, data) =>
    (await menuApi.put(`/menu-items/${id}/images/${imageId}`, data)).data,
  removeImage: async (id, imageId) => {
    await menuApi.delete(`/menu-items/${id}/images/${imageId}`);
  },
};
