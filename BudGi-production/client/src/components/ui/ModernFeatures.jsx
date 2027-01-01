import React from 'react';
import { motion } from 'framer-motion';
import useStore from '../../store/useStore';
import './ModernFeatures.css';

const FEATURES = [
  {
    id: 'overview',
    num: '01',
    title: 'Unified balance & activity',
    desc: 'Every bank alert, UPI spend, and credit lands in one clean ledger sorted by merchant and category.',
    darkImg: '/mockup/dark/dashboard.jpg',
    lightImg: '/mockup/light/dashboard.jpg',
    alt: 'BudGi balance and recent activity screen',
    meta: 'Web + Android sync',
  },
  {
    id: 'budgets',
    num: '02',
    title: 'Clear spending limits',
    desc: 'Track monthly category caps against live pace so you know when to slow down days before month-end.',
    darkImg: '/mockup/dark/planner.jpg',
    lightImg: '/mockup/light/planner.jpg',
    alt: 'BudGi monthly budget planner screen',
    meta: 'Real-time pacing',
  },
  {
    id: 'goals',
    num: '03',
    title: 'Dedicated savings milestones',
    desc: 'Ring-fence money for travel, hardware, or emergency reserves without touching your daily spend pool.',
    darkImg: '/mockup/dark/goals.jpg',
    lightImg: '/mockup/light/goals.jpg',
    alt: 'BudGi savings goals progress screen',
    meta: 'Zero balance drift',
  },
];

export default function ModernFeatures() {
  const theme = useStore((s) => s.theme) || 'dark';
  const isDark = theme === 'dark';

  return (
    <div className="feat-grid">
      {FEATURES.map((f, i) => (
        <motion.article
          key={f.id}
          className="feat-card"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.2 }}
          transition={{ duration: 0.44, delay: i * 0.06, ease: [0.22, 1, 0.36, 1] }}
          whileHover={{ y: -4, transition: { type: 'spring', stiffness: 320, damping: 24 } }}
        >
          <span className="feat-top-beam" aria-hidden="true" />
          <div className="feat-media">
            <img
              src={isDark ? f.darkImg : f.lightImg}
              alt={f.alt}
              className="feat-img"
              loading="lazy"
            />
          </div>
          <div className="feat-body">
            <div className="feat-meta-row">
              <span className="feat-num">{f.num}</span>
              <span className="feat-meta">{f.meta}</span>
            </div>
            <h3 className="feat-title">{f.title}</h3>
            <p className="feat-desc">{f.desc}</p>
          </div>
        </motion.article>
      ))}
    </div>
  );
}
