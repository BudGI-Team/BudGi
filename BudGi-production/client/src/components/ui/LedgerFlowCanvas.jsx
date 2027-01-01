import React from 'react';
import './LedgerFlowCanvas.css';

/**
 * LedgerFlowCanvas — Meaningful architectural backdrop symbolizing BudGi's core concept:
 * fragmented payment streams (UPI, SMS, Cards, Bills) converging through a double-entry
 * plane into clean, balanced parallel ledger tracks.
 */
export default function LedgerFlowCanvas({ variant = 'hero', className = '' }) {
  return (
    <div className={`lfc-root lfc-${variant} ${className}`} aria-hidden="true">
      <div className="lfc-grid" />
      <svg
        className="lfc-svg"
        viewBox="0 0 1440 760"
        preserveAspectRatio="xMidYMid slice"
        fill="none"
      >
        <defs>
          <linearGradient id="lfcLineFade" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stopColor="currentColor" stopOpacity="0" />
            <stop offset="30%" stopColor="currentColor" stopOpacity="0.16" />
            <stop offset="70%" stopColor="currentColor" stopOpacity="0.22" />
            <stop offset="100%" stopColor="currentColor" stopOpacity="0" />
          </linearGradient>
          <linearGradient id="lfcPulse" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stopColor="currentColor" stopOpacity="0" />
            <stop offset="50%" stopColor="currentColor" stopOpacity="0.85" />
            <stop offset="100%" stopColor="currentColor" stopOpacity="0" />
          </linearGradient>
        </defs>

        {/* Converging payment input channels -> optical vertical ledger bar at x=760 */}
        <path d="M 80 120 C 360 120, 520 310, 760 310 L 1420 310" stroke="url(#lfcLineFade)" strokeWidth="1.2" />
        <path d="M 40 280 C 340 280, 520 355, 760 355 L 1420 355" stroke="url(#lfcLineFade)" strokeWidth="1.2" />
        <path d="M 100 470 C 380 470, 520 400, 760 400 L 1420 400" stroke="url(#lfcLineFade)" strokeWidth="1.2" />
        <path d="M 60 640 C 380 640, 540 445, 760 445 L 1420 445" stroke="url(#lfcLineFade)" strokeWidth="1.2" />

        {/* Delicate living laminar signal pulses flowing along each channel */}
        <path className="lfc-pulse p1" d="M 80 120 C 360 120, 520 310, 760 310 L 1420 310" stroke="url(#lfcPulse)" strokeWidth="1.6" strokeLinecap="round" />
        <path className="lfc-pulse p2" d="M 40 280 C 340 280, 520 355, 760 355 L 1420 355" stroke="url(#lfcPulse)" strokeWidth="1.6" strokeLinecap="round" />
        <path className="lfc-pulse p3" d="M 100 470 C 380 470, 520 400, 760 400 L 1420 400" stroke="url(#lfcPulse)" strokeWidth="1.6" strokeLinecap="round" />
        <path className="lfc-pulse p4" d="M 60 640 C 380 640, 540 445, 760 445 L 1420 445" stroke="url(#lfcPulse)" strokeWidth="1.6" strokeLinecap="round" />

        {/* Vertical double-entry reconciliation gate */}
        <line x1="760" y1="260" x2="760" y2="496" stroke="currentColor" strokeOpacity="0.18" strokeWidth="1" strokeDasharray="3 5" />
        <circle cx="760" cy="310" r="3" fill="currentColor" fillOpacity="0.45" />
        <circle cx="760" cy="355" r="3" fill="currentColor" fillOpacity="0.45" />
        <circle cx="760" cy="400" r="3" fill="currentColor" fillOpacity="0.45" />
        <circle cx="760" cy="445" r="3" fill="currentColor" fillOpacity="0.45" />
      </svg>
    </div>
  );
}
