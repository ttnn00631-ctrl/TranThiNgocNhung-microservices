import Modal from "./Modal";

export default function ConfirmDialog({
  open,
  title = "Xác nhận",
  message,
  confirmText = "Xác nhận",
  danger = false,
  onConfirm,
  onClose,
}) {
  if (!open) return null;

  return (
    <Modal
      title={title}
      onClose={onClose}
      footer={
        <>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Hủy
          </button>
          <button type="button" className={`btn ${danger ? "btn-danger-ghost" : "btn-primary"}`} onClick={onConfirm}>
            {confirmText}
          </button>
        </>
      }
    >
      <p>{message}</p>
    </Modal>
  );
}
