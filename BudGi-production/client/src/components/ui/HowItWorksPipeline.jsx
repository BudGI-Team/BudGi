import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Smartphone,
  Receipt,
  Activity,
  Bot,
  CheckCircle2,
  ArrowRight,
  ArrowLeft,
  ShieldCheck,
  Zap,
  Layers,
  Pause,
  Play,
  Sparkles,
} from '../../lib/icons';
import Icon3D from './Icon3D';
import LaminarCard from './LaminarCard';
import './HowItWorksPipeline.css';

const FLOW_STEPS = [
  {
    id: 'capture',
    num: '01',
    name: 'Capture',
    summary: 'Bank SMS & UPI alerts parsed locally.',
    stat: '< 3.8ms',
    icon: Smartphone,
    variant: 'cyan',
    accent: 'cyan',
    pill: 'STAGE 01 · ON-DEVICE INGESTION',
    title: 'You pay. BudGi captures it before your phone locks.',
    desc: 'Incoming UPI and bank SMS alerts pass through compiled regex automata directly on your device. No raw SMS text ever leaves your phone.',
    points: [
      'Sub-4ms local parser across 40+ Indian banks & rails',
      'Auto-detects Swiggy, Blinkit, Zomato, Uber, Zerodha & UPI',
      'Zero manual logging or forgotten coffee spends',
    ],
  },
  {
    id: 'classify',
    num: '02',
    name: 'Classify',
    summary: 'Receipts & splits settled with integer precision.',
    stat: '0.00% drift',
    icon: Receipt,
    variant: 'emerald',
    accent: 'emerald',
    pill: 'STAGE 02 · DOUBLE-ENTRY LEDGER',
    title: 'Clean, balanced double-entry accounting automatically.',
    desc: 'Every transaction and scanned bill posts as a balanced debit/credit pair using integer-paisa math — eliminating rounding errors and phantom balances.',
    points: [
      'OCR extracts line items, merchant GSTIN & taxes cleanly',
      'Strict double-entry invariant verifies every ledger write',
      'Instant envelope allocation with full audit trail',
    ],
  },
  {
    id: 'protect',
    num: '03',
    name: 'Protect',
    summary: 'Live burn velocity & daily safe allowance.',
    stat: '64d runway',
    icon: Activity,
    variant: 'amber',
    accent: 'amber',
    pill: 'STAGE 03 · ADAPTIVE GUARDRAILS',
    title: 'Know your safe spend before a budget breaks.',
    desc: 'Rolling velocity modeling compares today’s pace against upcoming bills, SIPs, and reserves — surfacing calm early nudges days before an overrun.',
    points: [
      'Live daily Safe-to-Spend allowance updated every entry',
      'Detects recurring subscriptions & upcoming auto-debits',
      'One-tap rebalance from your protected surplus buffer',
    ],
  },
  {
    id: 'guide',
    num: '04',
    name: 'Guide',
    summary: 'Private Copilot grounded in your actual ledger.',
    stat: 'Private AI',
    icon: Bot,
    variant: 'slate',
    accent: 'cyan',
    pill: 'STAGE 04 · LEDGER COPILOT',
    title: 'Ask anything. Get math-verified answers.',
    desc: 'Powered by Groq LLaMA 3.3 inference grounded strictly in your verified account totals — crisp answers tailored to your real cashflow, never generic tips.',
    points: [
      'Sub-100ms answers from verified double-entry totals',
      'Flags anomalies, spikes & unused recurring charges',
      'Zero ad brokers, zero credit bureau syndication',
    ],
  },
];

export default function HowItWorksPipeline() {
  const [activeIdx, setActiveIdx] = useState(0);
  const [isPlaying, setIsPlaying] = useState(true);
  const [isHovered, setIsHovered] = useState(false);

  useEffect(() => {
    if (!isPlaying || isHovered) return;
    const id = setInterval(() => {
      setActiveIdx((prev) => (prev + 1) % FLOW_STEPS.length);
    }, 5200);
    return () => clearInterval(id);
  }, [isPlaying, isHovered]);

  const current = FLOW_STEPS[activeIdx];
  const goPrev = () => setActiveIdx((p) => (p - 1 + FLOW_STEPS.length) % FLOW_STEPS.length);
  const goNext = () => setActiveIdx((p) => (p + 1) % FLOW_STEPS.length);

  return (
    <section
      className="lf-section"
      id="how"
      aria-label="How BudGi Living Flow Architecture Works"
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
    >
      {/* Full-bleed living atmospheric backdrop + laminar horizon glow */}
      <div className="lf-backdrop" aria-hidden="true">
        <div className="lf-ambient-key" />
        <div className="lf-ambient-counter" />
        <div className="lf-mesh-lines" />
      </div>

      <div className="lf-inner">
        <motion.div
          className="lf-header"
          initial={{ opacity: 0, y: 24 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, margin: '-80px' }}
          transition={{ duration: 0.65, ease: [0.22, 1, 0.36, 1] }}
        >
          <div className="section-pill">
            <Layers size={12} /> Living Flow Architecture
          </div>
          <h2 className="section-heading">
            From payment tap to <span className="gradient-text">financial clarity</span>
          </h2>
          <p className="section-sub">
            Four connected stages working silently in real time — laminar, deterministic, and built for Indian UPI.
          </p>
        </motion.div>

        {/* ── Living Laminar River & 4 Balanced Equal-Height Nodes ── */}
        <div className="lf-river-wrap">
          <svg
            className="lf-river-svg"
            viewBox="0 0 1200 120"
            preserveAspectRatio="none"
            aria-hidden="true"
          >
            <defs>
              <linearGradient id="lfStreamBase" x1="0%" y1="0%" x2="100%" y2="0%">
                <stop offset="0%" stopColor="var(--accent)" stopOpacity="0.18" />
                <stop offset="50%" stopColor="var(--green)" stopOpacity="0.22" />
                <stop offset="100%" stopColor="var(--accent-bright)" stopOpacity="0.18" />
              </linearGradient>
              <linearGradient id="lfStreamPulse" x1="0%" y1="0%" x2="100%" y2="0%">
                <stop offset="0%" stopColor="transparent" />
                <stop offset="45%" stopColor="var(--accent-bright)" stopOpacity="0.95" />
                <stop offset="65%" stopColor="var(--green)" stopOpacity="0.9" />
                <stop offset="100%" stopColor="transparent" />
              </linearGradient>
            </defs>
            <path
              d="M 40 60 C 200 18, 280 102, 420 60 S 660 18, 800 60 S 1020 102, 1160 60"
              fill="none"
              stroke="url(#lfStreamBase)"
              strokeWidth="2.5"
            />
            <path
              className="lf-stream-flow"
              d="M 40 60 C 200 18, 280 102, 420 60 S 660 18, 800 60 S 1020 102, 1160 60"
              fill="none"
              stroke="url(#lfStreamPulse)"
              strokeWidth="3"
              strokeLinecap="round"
            />
            <path
              className="lf-stream-flow lf-stream-flow-delay"
              d="M 40 72 C 210 34, 290 108, 430 70 S 670 30, 810 70 S 1030 108, 1160 68"
              fill="none"
              stroke="url(#lfStreamPulse)"
              strokeWidth="1.5"
              strokeLinecap="round"
              opacity="0.55"
            />
          </svg>

          <div className="lf-nodes-grid" role="tablist" aria-label="Flow stages">
            {FLOW_STEPS.map((step, idx) => {
              const isActive = idx === activeIdx;
              return (
                <button
                  key={step.id}
                  type="button"
                  role="tab"
                  aria-selected={isActive}
                  className={`lf-node-btn ${isActive ? 'is-active' : ''}`}
                  onClick={() => setActiveIdx(idx)}
                >
                  <LaminarCard
                    accent={step.accent}
                    className={`lf-node-card ${isActive ? 'is-active' : ''}`}
                    delay={idx * 0.07}
                  >
                    <div className="lf-node-top">
                      <Icon3D icon={step.icon} variant={step.variant} size="md" />
                      <span className="lf-node-num">{step.num}</span>
                    </div>
                    <h3 className="lf-node-name">{step.name}</h3>
                    <p className="lf-node-summary">{step.summary}</p>
                    <div className="lf-node-foot">
                      <span className="lf-node-stat">{step.stat}</span>
                      <span className={`lf-node-dot ${isActive ? 'active' : ''}`} />
                    </div>
                    {isActive && (
                      <motion.span
                        layoutId="lfActiveBeam"
                        className="lf-active-beam"
                        transition={{ type: 'spring', stiffness: 320, damping: 28 }}
                      />
                    )}
                  </LaminarCard>
                </button>
              );
            })}
          </div>
        </div>

        {/* ── Live Refractive Stage Showcase (Balanced Equal Height) ── */}
        <LaminarCard accent={current.accent} className="lf-stage-card">
          <AnimatePresence mode="wait">
            <motion.div
              key={current.id}
              className="lf-stage-grid"
              initial={{ opacity: 0, filter: 'blur(8px)', y: 12 }}
              animate={{ opacity: 1, filter: 'blur(0px)', y: 0 }}
              exit={{ opacity: 0, filter: 'blur(8px)', y: -10 }}
              transition={{ duration: 0.36, ease: [0.22, 1, 0.36, 1] }}
            >
              {/* Left Explanation Column */}
              <div className="lf-stage-copy">
                <span className="lf-stage-pill">{current.pill}</span>
                <h3 className="lf-stage-title">{current.title}</h3>
                <p className="lf-stage-desc">{current.desc}</p>

                <ul className="lf-stage-points">
                  {current.points.map((pt) => (
                    <li key={pt}>
                      <CheckCircle2 size={16} className="lf-point-icon" />
                      <span>{pt}</span>
                    </li>
                  ))}
                </ul>

                <div className="lf-stage-controls">
                  <div className="lf-ctrl-group">
                    <button
                      type="button"
                      className="lf-ctrl-btn"
                      onClick={goPrev}
                      aria-label="Previous stage"
                    >
                      <ArrowLeft size={14} />
                    </button>
                    <button
                      type="button"
                      className="lf-ctrl-btn"
                      onClick={() => setIsPlaying((p) => !p)}
                      aria-label={isPlaying ? 'Pause auto flow' : 'Play auto flow'}
                    >
                      {isPlaying ? <Pause size={13} /> : <Play size={13} />}
                    </button>
                    <button
                      type="button"
                      className="lf-ctrl-btn"
                      onClick={goNext}
                      aria-label="Next stage"
                    >
                      <ArrowRight size={14} />
                    </button>
                  </div>
                  <div className="lf-progress-track">
                    <motion.div
                      key={`${current.id}-${isPlaying}`}
                      className="lf-progress-fill"
                      initial={{ scaleX: 0 }}
                      animate={{ scaleX: isPlaying && !isHovered ? 1 : (activeIdx + 1) / FLOW_STEPS.length }}
                      transition={{
                        duration: isPlaying && !isHovered ? 5.2 : 0.4,
                        ease: 'linear',
                      }}
                    />
                  </div>
                  <span className="lf-step-counter">
                    {current.num} / 0{FLOW_STEPS.length}
                  </span>
                </div>
              </div>

              {/* Right Live Interactive Visual */}
              <div className="lf-stage-visual">
                {activeIdx === 0 && (
                  <div className="lf-vis-stack">
                    <div className="lf-vis-tile">
                      <Icon3D icon={Zap} variant="cyan" size="sm" />
                      <div className="lf-vis-body">
                        <div className="lf-vis-row">
                          <strong>HDFC Bank · UPI Instant</strong>
                          <span className="lf-vis-time">3.4ms</span>
                        </div>
                        <p>Debited ₹480.00 to Blinkit Grocery · Ref 409218</p>
                      </div>
                    </div>

                    <div className="lf-vis-connector" aria-hidden="true">
                      <span className="lf-conn-line" />
                      <span className="lf-conn-chip">Regex Parsed On-Device</span>
                      <span className="lf-conn-line" />
                    </div>

                    <div className="lf-vis-tile lf-vis-tile-accent">
                      <Icon3D icon={CheckCircle2} variant="emerald" size="sm" />
                      <div className="lf-vis-body">
                        <div className="lf-vis-row">
                          <strong>Blinkit Grocery</strong>
                          <span className="lf-vis-amt neg">-₹480.00</span>
                        </div>
                        <p>Groceries · Zero raw SMS uploaded</p>
                      </div>
                    </div>
                  </div>
                )}

                {activeIdx === 1 && (
                  <div className="lf-vis-stack">
                    <div className="lf-vis-ledger-card">
                      <div className="lf-vis-ledger-head">
                        <span>Journal #BK-9412</span>
                        <span className="lf-vis-ok">Balanced</span>
                      </div>
                      <div className="lf-vis-ledger-rows">
                        <div className="lf-lr">
                          <span>expenses:groceries</span>
                          <span className="lf-lr-num pos">+₹181.00 DR</span>
                        </div>
                        <div className="lf-lr">
                          <span>assets:hdfc_savings</span>
                          <span className="lf-lr-num neg">-₹181.00 CR</span>
                        </div>
                        <div className="lf-lr lf-lr-total">
                          <span>Invariant check (Σ)</span>
                          <span className="lf-lr-num">0.00 Paisa Drift</span>
                        </div>
                      </div>
                    </div>
                    <div className="lf-vis-tile">
                      <Icon3D icon={Receipt} variant="emerald" size="sm" />
                      <div className="lf-vis-body">
                        <div className="lf-vis-row">
                          <strong>3 line items & GSTIN verified</strong>
                          <span className="lf-vis-time">1.4s OCR</span>
                        </div>
                        <p>Milk ₹64 · Sourdough ₹55 · Butter ₹62</p>
                      </div>
                    </div>
                  </div>
                )}

                {activeIdx === 2 && (
                  <div className="lf-vis-stack">
                    <div className="lf-vis-metric-bar">
                      <div>
                        <span className="lf-vis-lbl">SAFE TO SPEND TODAY</span>
                        <div className="lf-vis-big">₹650 <span>/ day</span></div>
                      </div>
                      <span className="lf-vis-pill-ok">64d Runway</span>
                    </div>

                    {[
                      { name: 'Dining & Swiggy', spent: '₹4,280 / ₹5,000', pct: 85, color: 'var(--amber)' },
                      { name: 'Groceries', spent: '₹3,100 / ₹6,000', pct: 52, color: 'var(--green)' },
                      { name: 'Subscriptions', spent: '₹1,499 / ₹2,000', pct: 75, color: 'var(--accent)' },
                    ].map((row) => (
                      <div key={row.name} className="lf-env-row">
                        <div className="lf-env-top">
                          <span>{row.name}</span>
                          <span className="lf-env-amt">{row.spent}</span>
                        </div>
                        <div className="lf-env-track">
                          <motion.div
                            className="lf-env-fill"
                            style={{ background: row.color }}
                            initial={{ width: 0 }}
                            animate={{ width: `${row.pct}%` }}
                            transition={{ duration: 0.75, ease: [0.22, 1, 0.36, 1] }}
                          />
                        </div>
                      </div>
                    ))}
                  </div>
                )}

                {activeIdx === 3 && (
                  <div className="lf-vis-stack">
                    <div className="lf-chat-user">
                      Can I afford a ₹12,000 weekend trip to Goa?
                    </div>
                    <div className="lf-chat-ai">
                      <div className="lf-chat-head">
                        <Icon3D icon={Sparkles} variant="cyan" size="xs" />
                        <span>BudGi Copilot · Verified Ledger</span>
                      </div>
                      <p>
                        Yes. After reserving <strong>₹28,500</strong> for rent and your{' '}
                        <strong>₹15,000</strong> SIP, you keep an{' '}
                        <strong>₹18,400</strong> discretionary buffer with 64 days of runway intact.
                      </p>
                      <div className="lf-chat-tags">
                        <span>
                          <ShieldCheck size={12} /> ₹6,400 reserve locked
                        </span>
                        <span>0 ads · Private inference</span>
                      </div>
                    </div>
                  </div>
                )}
              </div>
            </motion.div>
          </AnimatePresence>
        </LaminarCard>
      </div>
    </section>
  );
}
