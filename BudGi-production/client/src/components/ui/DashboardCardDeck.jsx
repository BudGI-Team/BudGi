import React, { useState, useRef } from 'react';
import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import {
  Wifi,
  Eye,
  EyeOff,
  TrendingUp,
  TrendingDown,
  ShieldCheck,
  Wallet,
  Vault,
} from '../../lib/icons';
import AnimatedNumber from './AnimatedNumber';
import './DashboardCardDeck.css';

function TrendPill({ trend }) {
  if (trend === undefined || trend === null) return null;
  const up = trend > 0;
  const down = trend < 0;
  return (
    <span className={`dcd-trend ${up ? 'up' : down ? 'down' : 'flat'}`}>
      {up ? <TrendingUp size={11} /> : down ? <TrendingDown size={11} /> : null}
      <span>{Math.abs(trend).toFixed(1)}%</span>
    </span>
  );
}

/**
 * DashboardCardDeck — Physical hard-metal BudGi ledger card paired with
 * compact anodized sub-cards for live Income, Expenses, Remaining Balance, and Savings.
 * Mirrors the hero BudgiCardStack hardware finish with zero neon or AI glow.
 */
export default function DashboardCardDeck({
  user,
  monthName,
  currency = 'INR',
  formatter,
  income = 0,
  expense = 0,
  balance = 0,
  savings = 0,
  incomeTrend = 0,
  expenseTrend = 0,
  balanceTrend = 0,
  savingsRate = null,
  goalSubvalue = '',
  loading = false,
}) {
  const [masked, setMasked] = useState(false);
  const [activeMetric, setActiveMetric] = useState('remaining');
  const stageRef = useRef(null);

  const px = useMotionValue(0.5);
  const py = useMotionValue(0.5);
  const sx = useSpring(px, { stiffness: 180, damping: 22 });
  const sy = useSpring(py, { stiffness: 180, damping: 22 });
  const tiltY = useTransform(sx, [0, 1], [-6, 6]);
  const tiltX = useTransform(sy, [0, 1], [5, -5]);

  const handleMove = (e) => {
    const el = stageRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const nx = Math.min(1, Math.max(0, (e.clientX - rect.left) / rect.width));
    const ny = Math.min(1, Math.max(0, (e.clientY - rect.top) / rect.height));
    px.set(nx);
    py.set(ny);
    el.style.setProperty('--dcx', `${(nx * 100).toFixed(1)}%`);
    el.style.setProperty('--dcy', `${(ny * 100).toFixed(1)}%`);
  };

  const handleLeave = () => {
    px.set(0.5);
    py.set(0.5);
  };

  const displayMoney = (val) => {
    if (masked) return '••••••';
    return formatter(val);
  };

  const cards = {
    remaining: {
      id: 'remaining',
      label: 'REMAINING BALANCE',
      value: balance,
      trend: balanceTrend,
      sub: `${monthName} · Net position`,
      finish: 'obsidian',
      icon: Wallet,
    },
    income: {
      id: 'income',
      label: 'TOTAL INCOME',
      value: income,
      trend: incomeTrend,
      sub: `${monthName} · Verified credits`,
      finish: 'graphite',
      icon: TrendingUp,
    },
    expense: {
      id: 'expense',
      label: 'TOTAL EXPENSES',
      value: expense,
      trend: expenseTrend,
      sub: `${monthName} · Outgoing spend`,
      finish: 'graphite',
      icon: TrendingDown,
    },
    savings: {
      id: 'savings',
      label: 'SAVINGS & RESERVE',
      value: savings,
      trend: savingsRate,
      sub: goalSubvalue || (savingsRate != null ? `${savingsRate}% savings rate` : 'Protected surplus'),
      finish: 'silver',
      icon: Vault,
    },
  };

  const heroCard = cards[activeMetric];
  const last4 = (user?._id || user?.id || '1052').toString().slice(-4).toUpperCase();
  const holder = (user?.name || 'BUDGI MEMBER').toUpperCase().slice(0, 22);
  const spendRatio = income > 0 ? Math.min(100, Math.round((expense / income) * 100)) : 0;

  return (
    <div className="dcd-grid">
      {/* Primary Physical Hard-Metal BudGi Card */}
      <div
        ref={stageRef}
        className="dcd-hero-stage"
        onPointerMove={handleMove}
        onPointerLeave={handleLeave}
      >
        <div className="dcd-floor-shadow" aria-hidden="true" />
        <motion.div
          className={`dcd-metal-card dcd-finish-${heroCard.finish}`}
          style={{ rotateX: tiltX, rotateY: tiltY, transformPerspective: 1000 }}
          initial={{ opacity: 0, y: 18, scale: 0.98 }}
          animate={{ opacity: 1, y: 0, scale: 1 }}
          transition={{ duration: 0.45, ease: [0.22, 1, 0.36, 1] }}
        >
          <span className="dcd-texture" aria-hidden="true" />
          <span className="dcd-specular" aria-hidden="true" />
          <span className="dcd-edge" aria-hidden="true" />

          {/* Top Bar */}
          <div className="dcd-top">
            <div className="dcd-chip-group">
              <span className="dcd-emv-chip" aria-hidden="true">
                <i />
                <i />
                <i />
                <i />
              </span>
              <Wifi size={14} className="dcd-contactless" />
              <span className="dcd-currency-tag">{currency}</span>
            </div>

            <div className="dcd-top-right">
              <button
                type="button"
                className="dcd-eye-btn"
                onClick={() => setMasked((m) => !m)}
                aria-label={masked ? 'Show amounts' : 'Hide amounts'}
                title={masked ? 'Show amounts' : 'Hide amounts'}
              >
                {masked ? <Eye size={14} /> : <EyeOff size={14} />}
              </button>
              <span className="dcd-wordmark">BudGi</span>
            </div>
          </div>

          {/* Core Amount */}
          <div className="dcd-center">
            <div className="dcd-label-row">
              <span className="dcd-eyebrow">{heroCard.label}</span>
              {!loading && <TrendPill trend={heroCard.trend} />}
            </div>

            <div className="dcd-balance">
              {loading ? (
                <span className="shimmer dcd-skel" />
              ) : masked ? (
                '••••••'
              ) : (
                <AnimatedNumber value={heroCard.value} formatter={formatter} />
              )}
            </div>

            <span className="dcd-sub">{heroCard.sub}</span>
          </div>

          {/* Inline Spend Bar & Metadata Footer */}
          <div className="dcd-foot">
            <div className="dcd-meta-left">
              <span className="dcd-pan">••••  ••••  ••••  {last4}</span>
              <span className="dcd-holder">{holder}</span>
            </div>

            <div className="dcd-meta-right">
              <span className="dcd-meta-k">UTILIZATION</span>
              <span className="dcd-meta-v">{masked ? '••%' : `${spendRatio}%`}</span>
            </div>
          </div>
        </motion.div>
      </div>

      {/* 2x2 Tactile Physical Companion Cards (click any card to inspect on main metal face) */}
      <div className="dcd-sub-grid">
        {['income', 'expense', 'remaining', 'savings'].map((key) => {
          const item = cards[key];
          const Icon = item.icon;
          const isActive = activeMetric === key;
          const toneClass =
            key === 'income'
              ? 'tone-green'
              : key === 'expense'
                ? 'tone-red'
                : key === 'savings'
                  ? 'tone-neutral'
                  : 'tone-neutral';
          return (
            <motion.button
              key={key}
              type="button"
              onClick={() => setActiveMetric(key)}
              className={`dcd-tile ${isActive ? 'is-active' : ''}`}
              whileTap={{ scale: 0.98 }}
            >
              <span className="dcd-tile-grain" aria-hidden="true" />
              <div className="dcd-tile-head">
                <span className="dcd-tile-label">{item.label.replace('TOTAL ', '')}</span>
                <span className={`dcd-tile-icon ${toneClass}`}>
                  <Icon size={13} strokeWidth={2.2} />
                </span>
              </div>

              <div className="dcd-tile-val">
                {loading ? (
                  <span className="shimmer dcd-tile-skel" />
                ) : (
                  displayMoney(item.value)
                )}
              </div>

              <div className="dcd-tile-foot">
                <span className="dcd-tile-sub">{key === 'savings' && savingsRate != null ? `${savingsRate}% rate` : 'vs prev mo'}</span>
                {!loading && <TrendPill trend={item.trend} />}
              </div>

              {isActive && (
                <motion.span
                  layoutId="dcdActiveEdge"
                  className="dcd-active-indicator"
                  transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                />
              )}
            </motion.button>
          );
        })}
        <div className="dcd-strip-note">
          <ShieldCheck size={12} />
          <span>Select any card to bring it forward on your primary ledger face.</span>
        </div>
      </div>
    </div>
  );
}
