import React, { useRef } from 'react';
import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import './LaminarCard.css';

/**
 * LaminarCard — Living optical glass surface with pointer-tracked refraction,
 * curved dual-rim glass shadow edges, and elastic rubber-blend touch physics.
 */
export default function LaminarCard({
  children,
  className = '',
  tilt = false,
  accent = 'neutral', // 'neutral' | 'cyan' | 'emerald' | 'amber'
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
  const rotateY = useTransform(smoothX, [0, 1], tilt ? [-5, 5] : [0, 0]);
  const rotateX = useTransform(smoothY, [0, 1], tilt ? [4.5, -4.5] : [0, 0]);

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
      className={`laminar-card laminar-accent-${accent} ${onClick ? 'laminar-clickable' : ''} ${className}`}
      style={{
        rotateX: tilt ? rotateX : undefined,
        rotateY: tilt ? rotateY : undefined,
        transformPerspective: tilt ? 960 : undefined,
        ...style,
      }}
      onPointerMove={handlePointerMove}
      onPointerLeave={handlePointerLeave}
      onClick={onClick}
      initial={{ opacity: 0, y: 20, scale: 0.985 }}
      whileInView={{ opacity: 1, y: 0, scale: 1 }}
      viewport={{ once: viewportOnce, margin: '-40px' }}
      transition={{
        duration: 0.56,
        delay,
        ease: [0.22, 1, 0.36, 1],
      }}
      whileHover={{
        y: -4,
        transition: { type: 'spring', stiffness: 320, damping: 22, mass: 0.85 },
      }}
      whileTap={{
        scale: 0.978,
        y: -1,
        transition: { type: 'spring', stiffness: 460, damping: 20, mass: 0.7 },
      }}
    >
      <span className="laminar-refract" aria-hidden="true" />
      <span className="laminar-edge-lip" aria-hidden="true" />
      <div className="laminar-content">{children}</div>
    </MotionTag>
  );
}
