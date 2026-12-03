import { useState } from "react";
import { menuItemService } from "../../services/menuItemService";
import { categoryService } from "../../services/categoryService";
import { useFetch } from "../../hooks/useFetch";
import { useToast } from "../../context/ToastContext";
import { getErrorMessage, getFieldErrors } from "../../utils/error";
import { formatVND } from "../../utils/format";
import PageHeader from "../../components/PageHeader";
import Modal from "../../components/Modal";
import FormField from "../../components/FormField";
import DrinkImage from "../../components/DrinkImage";
import { EmptyBox, ErrorBox, Loading } from "../../components/Loading";

const EMPTY = { name: "", description: "", price: "", imageUrl: "", available: true, categoryId: "" };

// ===================== Form thêm / sửa đồ uống =====================
function MenuItemForm({ item, categories, onClose, onSaved }) {
  const toast = useToast();
  const isEdit = Boolean(item.id);
  const [form, setForm] = useState({
    name: item.name,
    description: item.description || "",
    price: item.price,
    imageUrl: item.imageUrl || "",
    available: item.available,
    categoryId: item.categoryId || "",
  });
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);

  const set = (name) => (e) => setForm((f) => ({ ...f, [name]: e.target.value }));

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setErrors({});
    const payload = {
      ...form,
      price: form.price === "" ? null : Number(form.price),
      categoryId: form.categoryId === "" ? null : Number(form.categoryId),
      imageUrl: form.imageUrl.trim() || null,
    };
    try {
      if (isEdit) await menuItemService.update(item.id, payload);
      else await menuItemService.create(payload);
      toast.success(isEdit ? "Đã cập nhật đồ uống" : "Đã thêm đồ uống");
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
      title={isEdit ? "Sửa đồ uống" : "Thêm đồ uống"}
      onClose={onClose}
      footer={
        <>
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Hủy
          </button>
          <button type="submit" form="menu-item-form" className="btn btn-primary" disabled={saving}>
            {saving ? "Đang lưu..." : "Lưu"}
          </button>
        </>
      }
    >
      <form id="menu-item-form" onSubmit={handleSubmit} noValidate>
        <FormField label="Tên đồ uống" required error={errors.name}>
          <input className="input" autoFocus value={form.name} onChange={set("name")} />
        </FormField>
        <div className="form-row">
          <FormField label="Loại" required error={errors.categoryId}>
            <select className="input" value={form.categoryId} onChange={set("categoryId")}>
              <option value="">-- Chọn loại --</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </FormField>
          <FormField label="Giá gốc (VNĐ)" required error={errors.price}>
            <input className="input" type="number" min="0" step="1000" value={form.price} onChange={set("price")} />
          </FormField>
        </div>
        <FormField label="Mô tả" error={errors.description}>
          <textarea className="input" rows={3} value={form.description} onChange={set("description")} />
        </FormField>
        <FormField label="Đường dẫn ảnh" error={errors.imageUrl} hint="Có thể để trống hoặc quản lý ở mục Size & ảnh">
          <input className="input" value={form.imageUrl} onChange={set("imageUrl")} placeholder="https://..." />
        </FormField>
        <label className="check">
          <input type="checkbox" checked={form.available} onChange={(e) => setForm({ ...form, available: e.target.checked })} />
          Đang bán (bỏ chọn nếu tạm hết)
        </label>
      </form>
    </Modal>
  );
}

// ===================== Quản lý size =====================
function SizesSection({ item }) {
  const toast = useToast();
  const { data, loading, error, reload } = useFetch(() => menuItemService.getSizes(item.id), [item.id]);
  const [form, setForm] = useState({ sizeName: "", extraPrice: "" });
  const [editingId, setEditingId] = useState(null);
  const [errors, setErrors] = useState({});

  const resetForm = () => {
    setForm({ sizeName: "", extraPrice: "" });
    setEditingId(null);
    setErrors({});
  };

  async function handleSubmit(e) {
    e.preventDefault();
    setErrors({});
    const payload = { sizeName: form.sizeName, extraPrice: form.extraPrice === "" ? null : Number(form.extraPrice) };
    try {
      if (editingId) await menuItemService.updateSize(item.id, editingId, payload);
      else await menuItemService.addSize(item.id, payload);
      toast.success(editingId ? "Đã cập nhật size" : "Đã thêm size");
      resetForm();
      reload();
    } catch (err) {
      const fieldErrors = getFieldErrors(err);
      setErrors(Object.keys(fieldErrors).length ? fieldErrors : { sizeName: getErrorMessage(err) });
    }
  }

  async function handleDelete(size) {
    if (!window.confirm(`Xóa size ${size.sizeName}?`)) return;
    try {
      await menuItemService.removeSize(item.id, size.id);
      toast.success("Đã xóa size");
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <section className="sub-section">
      <h4>Size &amp; giá cộng thêm</h4>
      {loading && !data && <Loading />}
      {error && <ErrorBox message={error} onRetry={reload} />}
      {data && (
        <table className="table table-compact">
          <tbody>
            {data.length === 0 && (
              <tr>
                <td className="muted">Chưa có size, khách sẽ đặt theo giá gốc.</td>
              </tr>
            )}
            {data.map((s) => (
              <tr key={s.id}>
                <td>
                  <strong>{s.sizeName}</strong>
                </td>
                <td className="num">+{formatVND(s.extraPrice)}</td>
                <td className="actions-col">
                  <button
                    type="button"
                    className="link-btn"
                    onClick={() => {
                      setEditingId(s.id);
                      setForm({ sizeName: s.sizeName, extraPrice: s.extraPrice });
                      setErrors({});
                    }}
                  >
                    Sửa
                  </button>
                  <button type="button" className="link-btn danger" onClick={() => handleDelete(s)}>
                    Xóa
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <form className="inline-form" onSubmit={handleSubmit} noValidate>
        <FormField error={errors.sizeName}>
          <input
            className="input"
            placeholder="Tên size (M, L...)"
            value={form.sizeName}
            onChange={(e) => setForm({ ...form, sizeName: e.target.value })}
          />
        </FormField>
        <FormField error={errors.extraPrice}>
          <input
            className="input"
            type="number"
            min="0"
            step="1000"
            placeholder="Giá cộng thêm"
            value={form.extraPrice}
            onChange={(e) => setForm({ ...form, extraPrice: e.target.value })}
          />
        </FormField>
        <button type="submit" className="btn btn-primary btn-sm">
          {editingId ? "Cập nhật" : "Thêm size"}
        </button>
        {editingId && (
          <button type="button" className="btn btn-ghost btn-sm" onClick={resetForm}>
            Hủy
          </button>
        )}
      </form>
    </section>
  );
}

// ===================== Quản lý ảnh =====================
function ImagesSection({ item, onChanged }) {
  const toast = useToast();
  const { data, loading, error, reload } = useFetch(() => menuItemService.getImages(item.id), [item.id]);
  const [form, setForm] = useState({ imageUrl: "", primaryImage: false });
  const [errors, setErrors] = useState({});

  async function handleSubmit(e) {
    e.preventDefault();
    setErrors({});
    try {
      await menuItemService.addImage(item.id, form);
      toast.success("Đã thêm ảnh");
      setForm({ imageUrl: "", primaryImage: false });
      reload();
      onChanged();
    } catch (err) {
      const fieldErrors = getFieldErrors(err);
      setErrors(Object.keys(fieldErrors).length ? fieldErrors : { imageUrl: getErrorMessage(err) });
    }
  }

  async function handleSetPrimary(img) {
    try {
      await menuItemService.updateImage(item.id, img.id, { imageUrl: img.imageUrl, primaryImage: true });
      toast.success("Đã đặt làm ảnh đại diện");
      reload();
      onChanged();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  async function handleDelete(img) {
    if (!window.confirm("Xóa ảnh này?")) return;
    try {
      await menuItemService.removeImage(item.id, img.id);
      toast.success("Đã xóa ảnh");
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <section className="sub-section">
      <h4>Hình ảnh</h4>
      {loading && !data && <Loading />}
      {error && <ErrorBox message={error} onRetry={reload} />}
      {data && data.length === 0 && <p className="muted">Chưa có ảnh nào.</p>}
      {data && data.length > 0 && (
        <div className="image-grid">
          {data.map((img) => (
            <div key={img.id} className="image-tile">
              <DrinkImage src={img.imageUrl} alt="" seed={img.id} className="image-tile-img" />
              {img.primaryImage && <span className="badge badge-ok">Đại diện</span>}
              <div className="image-tile-actions">
                {!img.primaryImage && (
                  <button type="button" className="link-btn" onClick={() => handleSetPrimary(img)}>
                    Đặt đại diện
                  </button>
                )}
                <button type="button" className="link-btn danger" onClick={() => handleDelete(img)}>
                  Xóa
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
      <form className="inline-form" onSubmit={handleSubmit} noValidate>
        <FormField error={errors.imageUrl}>
          <input
            className="input"
            placeholder="https://... (đường dẫn ảnh)"
            value={form.imageUrl}
            onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
          />
        </FormField>
        <label className="check">
          <input
            type="checkbox"
            checked={form.primaryImage}
            onChange={(e) => setForm({ ...form, primaryImage: e.target.checked })}
          />
          Ảnh đại diện
        </label>
        <button type="submit" className="btn btn-primary btn-sm">
          Thêm ảnh
        </button>
      </form>
    </section>
  );
}

// ===================== Trang chính =====================
export default function MenuItemsPage() {
  const toast = useToast();
  const [categoryId, setCategoryId] = useState("");
  const [keyword, setKeyword] = useState("");

  const categories = useFetch(() => categoryService.getAll());
  const { data, loading, error, reload } = useFetch(
    () => menuItemService.getAll({ categoryId: categoryId || undefined, keyword: keyword.trim() || undefined }),
    [categoryId, keyword]
  );

  const [editing, setEditing] = useState(null);
  const [detail, setDetail] = useState(null);

  async function handleDelete(item) {
    if (!window.confirm(`Xóa đồ uống "${item.name}"? Size và ảnh của món cũng bị xóa.`)) return;
    try {
      await menuItemService.remove(item.id);
      toast.success("Đã xóa đồ uống");
      reload();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <div className="admin-page">
      <PageHeader title="Đồ uống" subtitle="Quản lý thực đơn: giá, size, hình ảnh, trạng thái còn bán">
        <button
          type="button"
          className="btn btn-primary"
          disabled={!categories.data}
          onClick={() => setEditing(EMPTY)}
        >
          + Thêm đồ uống
        </button>
      </PageHeader>

      <div className="toolbar">
        <select className="input" value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
          <option value="">Tất cả loại</option>
          {(categories.data || []).map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
        <input className="input" placeholder="🔍 Tìm theo tên..." value={keyword} onChange={(e) => setKeyword(e.target.value)} />
      </div>

      {loading && !data && <Loading />}
      {error && <ErrorBox message={error} onRetry={reload} />}
      {data && data.length === 0 && <EmptyBox text="Không có đồ uống nào." />}
      {data && data.length > 0 && (
        <div className="card table-card">
          <table className="table">
            <thead>
              <tr>
                <th></th>
                <th>Tên đồ uống</th>
                <th>Loại</th>
                <th className="num">Giá gốc</th>
                <th>Size</th>
                <th>Trạng thái</th>
                <th className="actions-col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {data.map((i) => (
                <tr key={i.id}>
                  <td className="thumb-col">
                    <DrinkImage src={i.imageUrl} alt={i.name} seed={i.id} className="thumb" />
                  </td>
                  <td>
                    <strong>{i.name}</strong>
                    <div className="muted small clamp">{i.description}</div>
                  </td>
                  <td>{i.categoryName}</td>
                  <td className="num">{formatVND(i.price)}</td>
                  <td className="muted">{i.sizes.map((s) => s.sizeName).join(", ") || "—"}</td>
                  <td>
                    <span className={`badge ${i.available ? "badge-ok" : "badge-bad"}`}>{i.available ? "Đang bán" : "Tạm hết"}</span>
                  </td>
                  <td className="actions-col">
                    <button type="button" className="link-btn" onClick={() => setDetail(i)}>
                      Size &amp; ảnh
                    </button>
                    <button type="button" className="link-btn" onClick={() => setEditing(i)}>
                      Sửa
                    </button>
                    <button type="button" className="link-btn danger" onClick={() => handleDelete(i)}>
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
        <MenuItemForm
          item={editing}
          categories={categories.data || []}
          onClose={() => setEditing(null)}
          onSaved={() => {
            setEditing(null);
            reload();
          }}
        />
      )}

      {detail && (
        <Modal
          wide
          title={`Size & ảnh – ${detail.name}`}
          onClose={() => {
            setDetail(null);
            reload();
          }}
        >
          <SizesSection item={detail} />
          <ImagesSection item={detail} onChanged={reload} />
        </Modal>
      )}
    </div>
  );
}
