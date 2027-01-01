// ── Currency formatting ───────────────────────────────────────
export function fmt(n, currency = 'INR', compact = false) {
  if (n === null || n === undefined || isNaN(n)) return '';
  const num = Number(n);
  const isNeg = num < 0;
  const absNum = Math.abs(num);
  const sym = currency === 'INR' ? '₹' : currency === 'USD' ? '$' : currency;

  if (compact) {
    let formatted = '';
    if (absNum >= 10000000) formatted = `${(absNum / 10000000).toFixed(2)}Cr`;
    else if (absNum >= 100000) formatted = `${(absNum / 100000).toFixed(2)}L`;
    else if (absNum >= 1000) formatted = `${(absNum / 1000).toFixed(1)}K`;
    else formatted = `${Math.round(absNum)}`;
    return `${isNeg ? '-' : ''}${sym}${formatted}`;
  }

  const formattedNum = absNum.toLocaleString(currency === 'INR' ? 'en-IN' : 'en-US', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  });

  return `${isNeg ? '-' : ''}${sym}${formattedNum}`;
}

// ── Date formatting ───────────────────────────────────────────
export function formatDate(date, style = 'medium') {
  if (!date) return '';
  const d = typeof date === 'string' ? new Date(date) : date;
  if (isNaN(d)) return '';
  const opts = {
    short: { day: 'numeric', month: 'short' },
    medium: { day: 'numeric', month: 'short', year: 'numeric' },
    long: { weekday: 'short', day: 'numeric', month: 'long', year: 'numeric' },
    month: { month: 'short', year: 'numeric' },
  };
  return d.toLocaleDateString('en-IN', opts[style] || opts.medium);
}

// ── Internal Hex to RGBA helper ───────────────────────────────
function hexToRgba(hex, alpha = 0.12) {
  if (!hex || typeof hex !== 'string' || !hex.startsWith('#')) return `rgba(126, 139, 155, ${alpha})`;
  let c = hex.substring(1);
  if (c.length === 3) c = c.split('').map((x) => x + x).join('');
  const num = parseInt(c, 16);
  if (isNaN(num)) return `rgba(126, 139, 155, ${alpha})`;
  const r = (num >> 16) & 255;
  const g = (num >> 8) & 255;
  const b = num & 255;
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

// ── Category metadata (clean, zero emoji chrome) ──────────────
const CATEGORY_META = {
  'Food & Dining': { color: '#E07A5F', badge: 'badge-food' },
  Food: { color: '#E07A5F', badge: 'badge-food' },
  Groceries: { color: '#1DBF81', badge: 'badge-groceries' },
  Shopping: { color: '#5C768D', badge: 'badge-shopping' },
  Transport: { color: '#4A90E2', badge: 'badge-transport' },
  Subscriptions: { color: '#64748B', badge: 'badge-subscriptions' },
  Rent: { color: '#D97706', badge: 'badge-rent' },
  'Utilities & Bills': { color: '#5C768D', badge: 'badge-bills' },
  Utilities: { color: '#5C768D', badge: 'badge-bills' },
  Bills: { color: '#5C768D', badge: 'badge-bills' },
  Insurance: { color: '#4F6FD4', badge: 'badge-insurance' },
  'Health & Wellness': { color: '#2A9D8F', badge: 'badge-health' },
  Health: { color: '#2A9D8F', badge: 'badge-health' },
  Entertainment: { color: '#D95D74', badge: 'badge-entertainment' },
  Investment: { color: '#2E7D5E', badge: 'badge-investment' },
  Education: { color: '#5C6BC0', badge: 'badge-education' },
  Recharge: { color: '#E67E52', badge: 'badge-recharge' },
  Transfer: { color: '#5A78A5', badge: 'badge-transfer' },
  Income: { color: '#1DBF81', badge: 'badge-income' },
  Salary: { color: '#1DBF81', badge: 'badge-income' },
  Freelance: { color: '#25A18E', badge: 'badge-income' },
  Travel: { color: '#3A9AB7', badge: 'badge-transport' },
  Other: { color: '#7E8B9B', badge: 'badge-other' },
  Others: { color: '#7E8B9B', badge: 'badge-other' },
};

export function getCategoryMeta(category) {
  if (!category) {
    return {
      color: '#7E8B9B',
      badge: 'badge-other',
      bg: 'rgba(126, 139, 155, 0.12)',
      border: 'rgba(126, 139, 155, 0.22)',
    };
  }
  const norm = String(category).toLowerCase().trim();
  const foundKey = Object.keys(CATEGORY_META).find(
    (k) => k.toLowerCase() === norm || norm.includes(k.toLowerCase()) || k.toLowerCase().includes(norm),
  );
  const base = foundKey
    ? CATEGORY_META[foundKey]
    : { color: '#7E8B9B', badge: 'badge-other' };
  return {
    ...base,
    bg: hexToRgba(base.color, 0.12),
    border: hexToRgba(base.color, 0.22),
  };
}

export const CATEGORIES = [
  'Food & Dining',
  'Groceries',
  'Shopping',
  'Transport',
  'Subscriptions',
  'Rent',
  'Utilities & Bills',
  'Insurance',
  'Health & Wellness',
  'Entertainment',
  'Investment',
  'Education',
  'Recharge',
  'Transfer',
  'Salary',
  'Freelance',
  'Income',
  'Others',
];

// ── Percentage & bounds ───────────────────────────────────────
export function pct(value, total) {
  if (!total) return 0;
  return Math.round((value / total) * 100);
}

export function clamp(value, min, max) {
  return Math.max(min, Math.min(max, value));
}

// ── Local storage helpers ─────────────────────────────────────
export const storage = {
  get: (key) => {
    try {
      return JSON.parse(localStorage.getItem(key));
    } catch {
      return null;
    }
  },
  set: (key, value) => {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch {
      /* ignore quota errors */
    }
  },
  remove: (key) => localStorage.removeItem(key),
};

// ── Class names helper ────────────────────────────────────────
export function cx(...classes) {
  return classes.filter(Boolean).join(' ');
}
