import axios from "axios";

// Kết nối Menu Service
export const menuApi = axios.create({
  baseURL: import.meta.env.VITE_MENU_API_URL,
  timeout: 10000,
});

// Kết nối Order Service
export const orderApi = axios.create({
  baseURL: import.meta.env.VITE_ORDER_API_URL,
  timeout: 10000,
});
