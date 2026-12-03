// Trạng thái đang tải / lỗi dùng chung cho các trang
export function Loading({ text = "Đang tải..." }) {
  return (
    <div className="state-box">
      <div className="spinner" />
      <p>{text}</p>
    </div>
  );
}

export function ErrorBox({ message, onRetry }) {
  return (
    <div className="state-box state-error">
      <p>⚠️ {message}</p>
      {onRetry && (
        <button type="button" className="btn btn-ghost" onClick={onRetry}>
          Thử lại
        </button>
      )}
    </div>
  );
}

export function EmptyBox({ text }) {
  return (
    <div className="state-box">
      <p>{text}</p>
    </div>
  );
}
