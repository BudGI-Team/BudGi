import React from 'react';
import './Icon3D.css';

/**
 * Icon3D — Sculpted 3D liquid-glass medallion icon (BudGi web parity with Android 3D medallions).
 * Replaces flat emojis with physically lit, depth-layered icons.
 */
export default function Icon3D({
  icon: Icon,
  variant = 'cyan',
  size = 'md',
  className = '',
  strokeWidth = 2.1,
  style,
}) {
  const iconPx =
    size === 'xs' ? 12 : size === 'sm' ? 15 : size === 'lg' ? 22 : size === 'xl' ? 28 : 18;

  return (
    <span
      className={`icon3d icon3d-${variant} icon3d-${size} ${className}`}
      style={style}
      aria-hidden="true"
    >
      <span className="icon3d-sheen" />
      <span className="icon3d-core">
        {Icon && <Icon size={iconPx} strokeWidth={strokeWidth} />}
      </span>
    </span>
  );
}
