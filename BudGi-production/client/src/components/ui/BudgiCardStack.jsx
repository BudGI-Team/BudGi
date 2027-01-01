import React, { useState, useRef } from 'react';
import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import { ShieldCheck, TrendingUp, Wifi, Activity } from '../../lib/icons';
import { useMediaQuery } from '../../hooks/useMediaQuery';
import './BudgiCardStack.css';

const DECK_CARDS = [
  {
    id: 'primary',
    variant: 'obsidian',
    label: 'SAFE TO SPEND',
    value: '₹24,800',
    sub: 'This month · Auto-balanced',
    number: '••••  ••••  ••••  1052',
    holder: 'BUDGI MEMBER',
    metaLabel: 'CYCLE',
    metaValue: '01/27',
    badgeIcon: ShieldCheck,
    badgeText: 'Double-Entry',
  },
  {
    id: 'runway',
    variant: 'cyan',
    label: 'RUNWAY PASS',
    value: '64 Days',
    sub: '₹1,397 / day safe burn pace',
    number: '••••  ••••  ••••  4821',
    holder: 'FLOW ENGINE',
    metaLabel: 'HEALTH',
    metaValue: 'GRADE A',
    badgeIcon: Activity,
    badgeText: 'Live Pace',
  },
  {
    id: 'vault',
    variant: 'emerald',
    label: 'SAVINGS VAULT',
    value: '+₹18,400',
    sub: 'Protected surplus buffer',
    number: '••••  ••••  ••••  9304',
    holder: 'RESERVE LOCK',
    metaLabel: 'RATE',
    metaValue: '+28.4%',
    badgeIcon: TrendingUp,
    badgeText: 'On Track',
  },
];

const SLOT_REST_DESKTOP = [
  { x: 0, y: 0, rotate: 0, scale: 1, zIndex: 3, opacity: 1 },
  { x: -30, y: -30, rotate: -6, scale: 0.92, zIndex: 2, opacity: 0.92 },
  { x: 30, y: -52, rotate: 6, scale: 0.85, zIndex: 1, opacity: 0.82 },
];

const SLOT_HOVER_DESKTOP = [
  { x: 0, y: 8, rotate: 0, scale: 1.02, zIndex: 3, opacity: 1 },
  { x: -50, y: -38, rotate: -8.5, scale: 0.94, zIndex: 2, opacity: 0.96 },
  { x: 50, y: -60, rotate: 8.5, scale: 0.88, zIndex: 1, opacity: 0.90 },
];

const SLOT_REST_MOBILE = [
  { x: 0, y: 0, rotate: 0, scale: 1, zIndex: 3, opacity: 1 },
  { x: -16, y: -24, rotate: -4.5, scale: 0.92, zIndex: 2, opacity: 0.92 },
  { x: 16, y: -42, rotate: 4.5, scale: 0.85, zIndex: 1, opacity: 0.84 },
];

const SLOT_HOVER_MOBILE = [
  { x: 0, y: 4, rotate: 0, scale: 1.01, zIndex: 3, opacity: 1 },
  { x: -22, y: -30, rotate: -6, scale: 0.93, zIndex: 2, opacity: 0.96 },
  { x: 22, y: -50, rotate: 6, scale: 0.87, zIndex: 1, opacity: 0.90 },
];

/**
 * BudgiCardStack — Compact, tactile hard-plastic BudGi card stack with
 * staggered entrance reveal, bevel thickness, metallic EMV chip, pointer tilt,
 * specular refraction sweep, and rubber elastic card cycling.
 */
export default function BudgiCardStack() {
  const stageRef = useRef(null);
  const isCompact = useMediaQuery('(max-width: 640px)');
  const [frontIndex, setFrontIndex] = useState(0);
  const [isHovered, setIsHovered] = useState(false);

  const slotRest = isCompact ? SLOT_REST_MOBILE : SLOT_REST_DESKTOP;
  const slotHover = isCompact ? SLOT_HOVER_MOBILE : SLOT_HOVER_DESKTOP;

  const px = useMotionValue(0.5);
  const py = useMotionValue(0.5);
  const sx = useSpring(px, { stiffness: 180, damping: 20 });
  const sy = useSpring(py, { stiffness: 180, damping: 20 });
  const tiltY = useTransform(sx, [0, 1], [-11, 11]);
  const tiltX = useTransform(sy, [0, 1], [9, -9]);

  const handleMove = (e) => {
    const el = stageRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const nx = Math.min(1, Math.max(0, (e.clientX - rect.left) / rect.width));
    const ny = Math.min(1, Math.max(0, (e.clientY - rect.top) / rect.height));
    px.set(nx);
    py.set(ny);
    el.style.setProperty('--cx', `${(nx * 100).toFixed(1)}%`);
    el.style.setProperty('--cy', `${(ny * 100).toFixed(1)}%`);
  };

  const handleLeave = () => {
    setIsHovered(false);
    px.set(0.5);
    py.set(0.5);
  };

  const cycleCard = () => {
    setFrontIndex((prev) => (prev + 1) % DECK_CARDS.length);
  };

  return (
    <div
      ref={stageRef}
      className="bcs-stage"
      onPointerMove={handleMove}
      onPointerEnter={() => setIsHovered(true)}
      onPointerLeave={handleLeave}
    >
      {/* Grounded floating depth shadow beneath the hard-plastic deck */}
      <div className={`bcs-floor-shadow ${isHovered ? 'lifted' : ''}`} aria-hidden="true" />

      <motion.div
        className="bcs-deck-pivot"
        style={{
          rotateX: tiltX,
          rotateY: tiltY,
          transformPerspective: 1100,
        }}
      >
        {DECK_CARDS.map((card, i) => {
          const slot = (i - frontIndex + DECK_CARDS.length) % DECK_CARDS.length;
          const pose = isHovered ? slotHover[slot] : slotRest[slot];
          const BadgeIcon = card.badgeIcon;
          const isFront = slot === 0;

          return (
            <motion.button
              key={card.id}
              type="button"
              onClick={cycleCard}
              className={`bcs-card bcs-card-${card.variant} ${isFront ? 'is-front' : ''}`}
              aria-label={`${card.label}: ${card.value}. Click to cycle card stack.`}
              initial={{
                opacity: 0,
                y: 88 - slot * 16,
                x: slot === 1 ? -48 : slot === 2 ? 48 : 0,
                rotate: slot === 1 ? -14 : slot === 2 ? 14 : -4,
                scale: 0.86,
              }}
              animate={{
                opacity: pose.opacity,
                x: pose.x,
                y: pose.y,
                rotate: pose.rotate,
                scale: pose.scale,
                zIndex: pose.zIndex,
              }}
              transition={{
                type: 'spring',
                stiffness: 240,
                damping: 22,
                mass: 0.9,
                delay: 0.14 + slot * 0.1,
              }}
              whileTap={{
                scale: pose.scale * 0.96,
                transition: { type: 'spring', stiffness: 480, damping: 20 },
              }}
            >
              {/* Hard-plastic beveled rim & brushed sheen */}
              <span className="bcs-plastic-edge" aria-hidden="true" />
              <span className="bcs-specular-sweep" aria-hidden="true" />
              <span className="bcs-texture" aria-hidden="true" />

              {/* Card header: EMV chip + contactless + brand mark */}
              <div className="bcs-top">
                <div className="bcs-chip-row">
                  <span className="bcs-emv-chip" aria-hidden="true">
                    <i />
                    <i />
                    <i />
                    <i />
                  </span>
                  <Wifi size={15} className="bcs-contactless" />
                </div>
                <span className="bcs-wordmark">BudGi</span>
              </div>

              {/* Card core metric */}
              <div className="bcs-mid">
                <span className="bcs-label">{card.label}</span>
                <div className="bcs-value-row">
                  <span className="bcs-value">{card.value}</span>
                  <span className="bcs-badge">
                    <BadgeIcon size={11} />
                    {card.badgeText}
                  </span>
                </div>
                <span className="bcs-sub">{card.sub}</span>
              </div>

              {/* Card bottom metadata */}
              <div className="bcs-bottom">
                <div className="bcs-meta-block">
                  <span className="bcs-number">{card.number}</span>
                  <span className="bcs-holder">{card.holder}</span>
                </div>
                <div className="bcs-meta-right">
                  <span className="bcs-meta-k">{card.metaLabel}</span>
                  <span className="bcs-meta-v">{card.metaValue}</span>
                </div>
              </div>
            </motion.button>
          );
        })}
      </motion.div>

      {/* Subtle interactive pagination dots */}
      <div className="bcs-dots" role="tablist" aria-label="Card deck selector">
        {DECK_CARDS.map((c, idx) => (
          <button
            key={c.id}
            type="button"
            role="tab"
            aria-selected={frontIndex === idx}
            aria-label={`Focus ${c.label} card`}
            className={`bcs-dot ${frontIndex === idx ? 'active' : ''}`}
            onClick={() => setFrontIndex(idx)}
          />
        ))}
        <span className="bcs-hint">Tap to cycle</span>
      </div>
    </div>
  );
}
