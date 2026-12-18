import { useState } from "react";
import { categoryService } from "../../services/categoryService";
import { useFetch } from "../../hooks/useFetch";
import { useToast } from "../../context/ToastContext";
import { getErrorMessage, getFieldErrors } from "../../utils/error";
import PageHeader from "../../components/PageHeader";
import Modal from "../../components/Modal";
import FormField from "../../components/FormField";
import { EmptyBox, ErrorBox, Loading } from "../../components/Loading";
import ConfirmDialog from "../../components/ConfirmDialog";

const EMPTY = { name: "", description: "" };

function CategoryForm({ category, onClose, onSaved }) {
  const toast = useToast();
  const isEdit = Boolean(category.id);
  const [form, setForm] = useState({ name: category.name, description: category.description || "" });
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
    try {
      if (isEdit) await categoryService.update(category.id, form);
      else await categoryService.create(form);
      toast.success(isEdit ? "Đã cập nhật loại đồ uống" : "Đã thêm loại đồ uống");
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
      title={isEdit ? "Sửa loại đồ uống" : "Thêm loại đồ uống"}
      onClose={onClose}
      footer={
        <>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Hủy
          </button>
          <button type="submit" form="category-form" className="btn btn-primary" disabled={saving}>
            {saving ? "Đang lưu..." : "Lưu"}
          </button>
        </>
      }
    >
      <form id="category-form" onSubmit={handleSubmit} noValidate>
        <FormField label="Tên loại" required error={errors.name}>
          <input className="input" autoFocus value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
        </FormField>
        <FormField label="Mô tả" error={errors.description}>
          <textarea
            className="input"
            rows={3}
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
          />
        </FormField>
      </form>
      <ConfirmDialog
        open={confirmOpen}
        title={isEdit ? "Xác nhận cập nhật loại" : "Xác nhận thêm loại"}
        message={isEdit ? `Cập nhật loại "${form.name}"?` : `Thêm loại "${form.name}"?`}
        confirmText={isEdit ? "Cập nhật" : "Thêm"}
        onClose={() => setConfirmOpen(false)}
        onConfirm={saveConfirmed}
      />
    </Modal>
  );
}

export default function CategoriesPage() {
  const toast = useToast();
  const { data, loading, error, reload } = useFetch(() => categoryService.getAll());
  const [editing, setEditing] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  async function handleDelete(c) {
    try {
      await categoryService.remove(c.id);
      setDeleteTarget(null);
      toast.success("Đã xóa loại đồ uống");
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <div className="admin-page">
      <PageHeader title="Loại đồ uống" subtitle="Nhóm đồ uống hiển thị trên thực đơn">
        <button type="button" className="btn btn-primary" onClick={() => setEditing(EMPTY)}>
          + Thêm loại
        </button>
      </PageHeader>

      {loading && !data && <Loading />}
      {error && <ErrorBox message={error} onRetry={reload} />}
      {data && data.length === 0 && <EmptyBox text="Chưa có loại đồ uống nào." />}
      {data && data.length > 0 && (
        <div className="card table-card">
          <table className="table">
            <thead>
              <tr>
                <th className="num">ID</th>
                <th>Tên loại</th>
                <th>Mô tả</th>
                <th className="actions-col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {data.map((c) => (
                <tr key={c.id}>
                  <td className="num">{c.id}</td>
                  <td>
                    <strong>{c.name}</strong>
                  </td>
                  <td className="muted">{c.description}</td>
                  <td className="actions-col">
                    <button type="button" className="link-btn" onClick={() => setEditing(c)}>
                      Sửa
                    </button>
                    <button type="button" className="link-btn danger" onClick={() => setDeleteTarget(c)}>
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
        <CategoryForm
          category={editing}
          onClose={() => setEditing(null)}
          onSaved={() => {
            setEditing(null);
            reload();
          }}
        />
      )}
      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xác nhận xóa loại"
        message={deleteTarget ? `Bạn có chắc muốn xóa loại "${deleteTarget.name}"?` : ""}
        confirmText="Xóa"
        danger
        onClose={() => setDeleteTarget(null)}
        onConfirm={() => deleteTarget && handleDelete(deleteTarget)}
      />
    </div>
  );
}
