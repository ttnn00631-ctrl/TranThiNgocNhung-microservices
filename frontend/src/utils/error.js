// Lấy thông báo lỗi dễ hiểu từ lỗi của Axios
export function getErrorMessage(err, fallback = "Đã có lỗi xảy ra, vui lòng thử lại") {
  if (err?.response) {
    return err.response.data?.message || fallback;
  }
  if (err?.request) {
    return "Không kết nối được máy chủ. Hãy kiểm tra các Microservice đã được khởi động chưa.";
  }
  return err?.message || fallback;
}

// Lỗi Validation từ Backend: { errors: { fieldName: "thông báo" } }
export function getFieldErrors(err) {
  return err?.response?.data?.errors ?? {};
}
