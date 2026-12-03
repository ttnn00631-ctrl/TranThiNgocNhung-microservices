import { Link, useParams } from "react-router-dom";
import { orderService } from "../../services/orderService";
import { useFetch } from "../../hooks/useFetch";
import { ErrorBox, Loading } from "../../components/Loading";
import OrderDetail from "../../components/OrderDetail";

export default function OrderSuccessPage() {
  const { id } = useParams();
  const { data: order, loading, error, reload } = useFetch(() => orderService.getById(id), [id]);

  return (
    <div className="container section narrow">
      <div className="success-head">
        <div className="success-icon">✓</div>
        <h1>Đặt hàng thành công!</h1>
        <p className="muted">
          Mã đơn của bạn là <strong>#{id}</strong>. Quán sẽ xác nhận và pha chế ngay.
        </p>
      </div>

      {loading && <Loading />}
      {error && <ErrorBox message={error} onRetry={reload} />}
      {order && (
        <div className="card">
          <OrderDetail order={order} />
        </div>
      )}

      <div className="center actions-row">
        <Link to={`/track/${id}`} className="btn btn-ghost">
          Theo dõi đơn hàng
        </Link>
        <Link to="/menu" className="btn btn-primary">
          Đặt thêm món
        </Link>
      </div>
    </div>
  );
}
