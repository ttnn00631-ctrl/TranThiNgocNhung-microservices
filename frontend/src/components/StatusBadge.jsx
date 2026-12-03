import { ORDER_STATUS } from "../utils/format";

export default function StatusBadge({ status }) {
  const info = ORDER_STATUS[status] || { label: status, tone: "done" };
  return <span className={`badge badge-${info.tone}`}>{info.label}</span>;
}
