import { Link, useNavigate } from "react-router-dom";
import { categoryService } from "../../services/categoryService";
import { menuItemService } from "../../services/menuItemService";
import { useFetch } from "../../hooks/useFetch";
import MenuItemCard from "../../components/MenuItemCard";
import { ErrorBox, Loading } from "../../components/Loading";

const STEPS = [
  { title: "Chọn đồ uống", text: "Xem thực đơn, chọn size, mức đường, đá và topping." },
  { title: "Thêm vào giỏ", text: "Kiểm tra lại đơn và tổng tiền dự kiến." },
  { title: "Đặt hàng", text: "Quán xác nhận, pha chế và báo khi đồ uống sẵn sàng." },
];

export default function HomePage() {
  const navigate = useNavigate();
  const categories = useFetch(() => categoryService.getAll());
  const featured = useFetch(async () => {
  const items = await menuItemService.getAll({ available: true });
  return [...items].sort((a, b) => b.soldCount - a.soldCount);
});
  return (
    <>
      <section className="hero">
        <div className="container hero-inner">
          <div className="hero-text">
            <span className="chip">Pha mới mỗi ngày</span>
            <h1>
              Một ly trà sữa <em>thơm béo</em>,<br /> cho ngày thêm dễ chịu.
            </h1>
            <p>Đặt đồ uống online, tùy chỉnh mức đường – đá – topping theo khẩu vị của bạn và nhận tại quán hoặc giao tận nơi.</p>
            <div className="hero-cta">
              <Link to="/menu" className="btn btn-primary btn-lg">
                Đặt món ngay
              </Link>
              <Link to="/track" className="btn btn-ghost btn-lg">
                Tra cứu đơn hàng
              </Link>
            </div>
          </div>
          <div className="hero-art" aria-hidden="true">
            <div className="hero-cup">TS</div>
          </div>
        </div>
      </section>

      <section className="container section">
        <h2 className="section-title">Danh mục</h2>
        {categories.loading && <Loading />}
        {categories.error && <ErrorBox message={categories.error} onRetry={categories.reload} />}
        {categories.data && (
          <div className="cat-grid">
            {categories.data.map((c) => (
              <Link key={c.id} to={`/menu?category=${c.id}`} className="cat-card">
                <strong>{c.name}</strong>
                <span>{c.description}</span>
              </Link>
            ))}
          </div>
        )}
      </section>

      <section className="container section">
        <div className="section-head">
          <h2 className="section-title">Món bán chạy</h2>
          <Link to="/menu" className="link-btn">
            Xem tất cả →
          </Link>
        </div>
        {featured.loading && <Loading />}
        {featured.error && <ErrorBox message={featured.error} onRetry={featured.reload} />}
        {featured.data && (
          <div className="menu-grid">
        {[...featured.data].sort((a, b) => b.soldCount - a.soldCount).slice(0, 4).map((item) => (
                <MenuItemCard key={item.id} item={item} onSelect={() => navigate("/menu")} />
            ))}
          </div>
        )}
      </section>

      <section className="container section">
        <h2 className="section-title">Đặt hàng thật dễ</h2>
        <div className="steps">
          {STEPS.map((s, idx) => (
            <div key={s.title} className="step">
              <span className="step-num">{idx + 1}</span>
              <h3>{s.title}</h3>
              <p>{s.text}</p>
            </div>
          ))}
        </div>
      </section>
    </>
  );
}
