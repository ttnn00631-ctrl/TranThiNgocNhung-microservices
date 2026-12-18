import { useEffect, useState } from "react";

const PALETTE = [
  ["#f3dcc0", "#b5683a"],
  ["#e4efdc", "#5c8a5e"],
  ["#f6dde2", "#c0647a"],
  ["#e3e7f3", "#6372b0"],
  ["#f7e8c4", "#c9962f"],
];

// Hiển thị ảnh đồ uống; nếu chưa có ảnh hoặc ảnh lỗi thì vẽ ly trà sữa thay thế
export default function DrinkImage({ src, alt = "", seed = 0, className = "" }) {
  const [failed, setFailed] = useState(false);

  useEffect(() => setFailed(false), [src]);

  const menuOrigin = (import.meta.env.VITE_MENU_API_URL || "http://localhost:8081/api").replace(/\/api\/?$/, "");
  const resolvedSrc = src?.startsWith("/uploads/") ? `${menuOrigin}${src}` : src;

  if (resolvedSrc && !failed) {
    return (
      <img
        className={`drink-img ${className}`}
        src={resolvedSrc}
        alt={alt}
        loading="lazy"
        onError={() => setFailed(true)}
      />
    );
  }

  const [bg, fg] = PALETTE[Math.abs(Number(seed) || 0) % PALETTE.length];
  return (
    <div className={`drink-img drink-fallback ${className}`} style={{ background: bg }} role="img" aria-label={alt}>
      <svg viewBox="0 0 64 64" width="48%" aria-hidden="true">
        <line x1="38" y1="4" x2="34" y2="20" stroke={fg} strokeWidth="3" strokeLinecap="round" />
        <rect x="14" y="18" width="36" height="6" rx="3" fill={fg} />
        <path
          d="M17 24h30l-3.5 32a4 4 0 0 1-4 3.5h-15a4 4 0 0 1-4-3.5z"
          fill="#fff"
          fillOpacity=".75"
          stroke={fg}
          strokeWidth="2.5"
        />
        <path d="M19 38h26l-1.6 18a3 3 0 0 1-3 2.5H23.6a3 3 0 0 1-3-2.5z" fill={fg} fillOpacity=".35" />
        <circle cx="26" cy="53" r="2.6" fill={fg} />
        <circle cx="33" cy="55" r="2.6" fill={fg} />
        <circle cx="39" cy="52" r="2.6" fill={fg} />
      </svg>
    </div>
  );
}
