// Nhãn + ô nhập + thông báo lỗi Validation từ Backend
export default function FormField({ label, error, hint, required = false, children }) {
  return (
    <div className={`field ${error ? "has-error" : ""}`}>
      {label && (
        <label className="field-label">
          {label} {required && <span className="req">*</span>}
        </label>
      )}
      {children}
      {hint && !error && <p className="field-hint">{hint}</p>}
      {error && <p className="field-error">{error}</p>}
    </div>
  );
}
