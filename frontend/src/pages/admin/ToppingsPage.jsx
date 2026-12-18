import { useState } from "react";
import { toppingService } from "../../services/toppingService";
import { useFetch } from "../../hooks/useFetch";
import { useToast } from "../../context/ToastContext";
import { getErrorMessage, getFieldErrors } from "../../utils/error";
import { formatVND } from "../../utils/format";
import PageHeader from "../../components/PageHeader";
import Modal from "../../components/Modal";
import FormField from "../../components/FormField";
import { EmptyBox, ErrorBox, Loading } from "../../components/Loading";
import ConfirmDialog from "../../components/ConfirmDialog";

const EMPTY = { name: "", price: "", available: true };

function ToppingForm({ topping, onClose, onSaved }) {
  const toast = useToast();
  const isEdit = Boolean(topping.id);
  const [form, setForm] = useState({ name: topping.name, price: topping.price, available: topping.available });
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setConfirmOpen(true);
  }

  async function saveConfirmed() {
    setConfirmOpen(false);
    setSaving(true);
    setErrors({});
    const payload = { ...form, price: form.price === "" ? null : Number(form.price) };
    try {
      if (isEdit) await toppingService.update(topping.id, payload);
      else await toppingService.create(payload);
      toast.success(isEdit ? "Đã cập nhật topping" : "Đã thêm topping");
      onSaved();
    } catch (err) {
      const fieldErrors = getFieldErrors(err);
      setErrors(Object.keys(fieldErrors).length ? fieldErrors : { name: getErrorMessage(err) });
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal
      title={isEdit ? "Sửa topping" : "Thêm topping"}
      onClose={onClose}
      footer={
        <>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Hủy
          </button>
          <button type="submit" form="topping-form" className="btn btn-primary" disabled={saving}>
            {saving ? "Đang lưu..." : "Lưu"}
          </button>
        </>
      }
    >
      <form id="topping-form" onSubmit={handleSubmit} noValidate>
        <FormField label="Tên topping" required error={errors.name}>
          <input className="input" autoFocus value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
        </FormField>
        <FormField label="Giá (VNĐ)" required error={errors.price}>
          <input
            className="input"
            type="number"
            min="0"
            step="1000"
            value={form.price}
            onChange={(e) => setForm({ ...form, price: e.target.value })}
          />
        </FormField>
        <label className="check">
          <input type="checkbox" checked={form.available} onChange={(e) => setForm({ ...form, available: e.target.checked })} />
          Đang bán
        </label>
      </form>
      <ConfirmDialog
        open={confirmOpen}
        title={isEdit ? "Xác nhận cập nhật topping" : "Xác nhận thêm topping"}
        message={isEdit ? `Cập nhật topping "${form.name}"?` : `Thêm topping "${form.name}"?`}
        confirmText={isEdit ? "Cập nhật" : "Thêm"}
        onClose={() => setConfirmOpen(false)}
        onConfirm={saveConfirmed}
      />
    </Modal>
  );
}

export default function ToppingsPage() {
  const toast = useToast();
  const { data, loading, error, reload } = useFetch(() => toppingService.getAll());
  const [editing, setEditing] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  async function handleDelete(t) {
    try {
      await toppingService.remove(t.id);
      setDeleteTarget(null);
      toast.success("Đã xóa topping");
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <div className="admin-page">
      <PageHeader title="Topping" subtitle="Các loại topping khách có thể thêm vào đồ uống">
        <button type="button" className="btn btn-primary" onClick={() => setEditing(EMPTY)}>
          + Thêm topping
        </button>
      </PageHeader>

      {loading && !data && <Loading />}
      {error && <ErrorBox message={error} onRetry={reload} />}
      {data && data.length === 0 && <EmptyBox text="Chưa có topping nào." />}
      {data && data.length > 0 && (
        <div className="card table-card">
          <table className="table">
            <thead>
              <tr>
                <th className="num">ID</th>
                <th>Tên topping</th>
                <th className="num">Giá</th>
                <th>Trạng thái</th>
                <th className="actions-col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {data.map((t) => (
                <tr key={t.id}>
                  <td className="num">{t.id}</td>
                  <td>
                    <strong>{t.name}</strong>
                  </td>
                  <td className="num">{formatVND(t.price)}</td>
                  <td>
                    <span className={`badge ${t.available ? "badge-ok" : "badge-bad"}`}>{t.available ? "Đang bán" : "Tạm hết"}</span>
                  </td>
                  <td className="actions-col">
                    <button type="button" className="link-btn" onClick={() => setEditing(t)}>
                      Sửa
                    </button>
                    <button type="button" className="link-btn danger" onClick={() => setDeleteTarget(t)}>
                      Xóa
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {editing && (
        <ToppingForm
          topping={editing}
          onClose={() => setEditing(null)}
          onSaved={() => {
            setEditing(null);
            reload();
          }}
        />
      )}
      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xác nhận xóa topping"
        message={deleteTarget ? `Bạn có chắc muốn xóa topping "${deleteTarget.name}"?` : ""}
        confirmText="Xóa"
        danger
        onClose={() => setDeleteTarget(null)}
        onConfirm={() => deleteTarget && handleDelete(deleteTarget)}
      />
    </div>
  );
}
