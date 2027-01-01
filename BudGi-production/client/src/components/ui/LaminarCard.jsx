import React, { useRef } from 'react';
import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import './LaminarCard.css';

/**
 * LaminarCard — Living optical glass surface with pointer-tracked refraction,
 * optional theme-aware sculpture backdrop image transition, curved dual-rim
 * glass shadow edges, and elastic rubber-blend touch physics.
 */
export default function LaminarCard({
  children,
  className = '',
  tilt = false,
  accent = 'neutral', // 'neutral' | 'cyan' | 'emerald' | 'amber'
  backdropImage = null,
  backdropOpacity = 0.22,
  backdropPosition = 'center center',
  onClick,
  style,
  delay = 0,
  viewportOnce = true,
  as = 'div',
}) {
  const ref = useRef(null);
  const mx = useMotionValue(0.5);
  const my = useMotionValue(0.5);
  const smoothX = useSpring(mx, { stiffness: 220, damping: 24 });
  const smoothY = useSpring(my, { stiffness: 220, damping: 24 });
  const rotateY = useTransform(smoothX, [0, 1], tilt ? [-4.5, 4.5] : [0, 0]);
  const rotateX = useTransform(smoothY, [0, 1], tilt ? [4, -4] : [0, 0]);
  const imgX = useTransform(smoothX, [0, 1], [8, -8]);
  const imgY = useTransform(smoothY, [0, 1], [6, -6]);

  const handlePointerMove = (e) => {
    const el = ref.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const px = Math.min(1, Math.max(0, (e.clientX - rect.left) / rect.width));
    const py = Math.min(1, Math.max(0, (e.clientY - rect.top) / rect.height));
    mx.set(px);
    my.set(py);
    el.style.setProperty('--lx', `${(px * 100).toFixed(1)}%`);
    el.style.setProperty('--ly', `${(py * 100).toFixed(1)}%`);
    el.style.setProperty('--lactive', '1');
  };

  const handlePointerLeave = () => {
    const el = ref.current;
    mx.set(0.5);
    my.set(0.5);
    if (el) {
      el.style.setProperty('--lactive', '0');
    }
  };

  const MotionTag = as === 'article' ? motion.article : as === 'button' ? motion.button : motion.div;

  return (
    <MotionTag
      ref={ref}
      type={as === 'button' ? 'button' : undefined}
      className={`laminar-card laminar-accent-${accent} ${backdropImage ? 'has-backdrop' : ''} ${onClick ? 'laminar-clickable' : ''} ${className}`}
      style={{
        rotateX: tilt ? rotateX : undefined,
        rotateY: tilt ? rotateY : undefined,
        transformPerspective: tilt ? 960 : undefined,
        '--backdrop-op': backdropOpacity,
        ...style,
      }}
      onPointerMove={handlePointerMove}
      onPointerLeave={handlePointerLeave}
      onClick={onClick}
      initial={{ opacity: 0, y: 18, scale: 0.985 }}
      whileInView={{ opacity: 1, y: 0, scale: 1 }}
      viewport={{ once: viewportOnce, margin: '-32px' }}
      transition={{
        duration: 0.5,
        delay,
        ease: [0.22, 1, 0.36, 1],
      }}
      whileHover={{
        y: -3,
        transition: { type: 'spring', stiffness: 320, damping: 22, mass: 0.85 },
      }}
      whileTap={
        onClick
          ? {
              scale: 0.978,
              y: -1,
              transition: { type: 'spring', stiffness: 460, damping: 20, mass: 0.7 },
            }
          : undefined
      }
    >
      {backdropImage && (
        <span className="laminar-backdrop-wrap" aria-hidden="true">
          <motion.img
            src={backdropImage}
            alt=""
            className="laminar-backdrop-img"
            style={{ x: imgX, y: imgY, objectPosition: backdropPosition }}
            decoding="async"
          />
          <span className="laminar-backdrop-scrim" />
        </span>
      )}
      <span className="laminar-refract" aria-hidden="true" />
      <span className="laminar-edge-lip" aria-hidden="true" />
      <div className="laminar-content">{children}</div>
    </MotionTag>
  );
}
