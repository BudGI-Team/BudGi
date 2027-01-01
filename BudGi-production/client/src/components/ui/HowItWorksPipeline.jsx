import React, { useState, useEffect, useRef } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Smartphone,
  Cpu,
  Scale,
  Gauge,
  Zap,
  Play,
  RotateCcw,
  ArrowRight,
  ShieldCheck,
  TrendingUp,
  Coffee,
  Home,
  ShoppingBag,
  CheckCircle2,
} from '../../lib/icons';
import Icon3D from './Icon3D';
import LaminarCard from './LaminarCard';
import LedgerFlowCanvas from './LedgerFlowCanvas';
import './HowItWorksPipeline.css';

const SCENARIOS = [
  {
    id: 'swiggy',
    label: 'Swiggy ₹340',
    icon: Coffee,
    variant: 'amber',
    merchant: 'Swiggy Instamart',
    amount: -340,
    amountText: '-₹340',
    category: 'Dining & Food',
    source: 'HDFC UPI Alert · Ref 409218',
    latency: '3.2ms',
    debit: 'expenses:dining (+₹340)',
    credit: 'assets:hdfc_bank (-₹340)',
    newDaily: '₹1,363 / day',
    copilotTip: 'Dining is at 82% for this cycle — 9 days left. Safe pace stays intact.',
    backdropPos: '25% 50%',
  },
  {
    id: 'blinkit',
    label: 'Blinkit ₹620',
    icon: ShoppingBag,
    variant: 'cyan',
    merchant: 'Blinkit Groceries',
    amount: -620,
    amountText: '-₹620',
    category: 'Groceries',
    source: 'ICICI UPI Push · Ref 882104',
    latency: '2.9ms',
    debit: 'expenses:groceries (+₹620)',
    credit: 'assets:icici_bank (-₹620)',
    newDaily: '₹1,335 / day',
    copilotTip: 'Groceries at 54% of monthly limit. Healthy pace with ₹2,760 headroom.',
    backdropPos: '50% 45%',
  },
  {
    id: 'rent',
    label: 'Rent ₹18,000',
    icon: Home,
    variant: 'coral',
    merchant: 'Apartment Rent',
    amount: -18000,
    amountText: '-₹18,000',
    category: 'Housing Fixed',
    source: 'Auto-Debit Mandate · NEFT',
    latency: '3.6ms',
    debit: 'expenses:housing (+₹18,000)',
    credit: 'assets:hdfc_bank (-₹18,000)',
    newDaily: '₹1,397 / day',
    copilotTip: 'Pre-reserved commitment cleared. Discretionary budget unaffected.',
    backdropPos: '72% 55%',
  },
  {
    id: 'salary',
    label: 'Salary +₹55,000',
    icon: TrendingUp,
    variant: 'emerald',
    merchant: 'Monthly Payroll',
    amount: 55000,
    amountText: '+₹55,000',
    category: 'Income',
    source: 'IMPS Credit · Verified',
    latency: '2.4ms',
    debit: 'assets:hdfc_bank (+₹55,000)',
    credit: 'income:payroll (-₹55,000)',
    newDaily: '₹2,180 / day',
    copilotTip: 'Reserve lock updated (+₹15,000 SIP auto-allocated). 92-day runway unlocked.',
    backdropPos: '85% 40%',
  },
];

const STATIONS = [
  { id: 'tap', step: '01', name: 'Payment Tap', desc: 'Alert hits device', icon: Smartphone, variant: 'cyan' },
  { id: 'parse', step: '02', name: 'Local Parse', desc: 'Regex · Zero upload', icon: Cpu, variant: 'amber' },
  { id: 'ledger', step: '03', name: 'Double-Entry', desc: 'Integer-paisa match', icon: Scale, variant: 'emerald' },
  { id: 'guide', step: '04', name: 'Live Runway', desc: 'Daily safe pace', icon: Gauge, variant: 'slate' },
];

export default function HowItWorksPipeline() {
  const [scenarioIdx, setScenarioIdx] = useState(0);
  const [activeStage, setActiveStage] = useState(0); // 0..3
  const [runCount, setRunCount] = useState(0);
  const [isAuto, setIsAuto] = useState(true);
  const timerRef = useRef(null);

  const scenario = SCENARIOS[scenarioIdx];

  // Auto-advance fluid pulse across the 4 living stations
  useEffect(() => {
    if (!isAuto) return;
    timerRef.current = setInterval(() => {
      setActiveStage((prev) => (prev + 1) % STATIONS.length);
    }, 1700);
    return () => clearInterval(timerRef.current);
  }, [isAuto, runCount]);

  const triggerScenario = (idx) => {
    setScenarioIdx(idx);
    setActiveStage(0);
    setIsAuto(true);
    setRunCount((c) => c + 1);
  };

  const replayFlow = () => {
    setActiveStage(0);
    setIsAuto(true);
    setRunCount((c) => c + 1);
  };

  const progressPct = ((activeStage + 1) / STATIONS.length) * 100;

  return (
    <section className="lf-section" id="how" aria-label="Live Interactive Money Flow">
      {/* Meaningful architectural flow backdrop */}
      <div className="lf-bg-wrap" aria-hidden="true">
        <LedgerFlowCanvas variant="subtle" />
        <div className="lf-bg-scrim" />
      </div>

      <div className="lf-inner">
        {/* Compact Header */}
        <motion.div
          className="lf-header"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, margin: '-40px' }}
          transition={{ duration: 0.55, ease: [0.22, 1, 0.36, 1] }}
        >
          <div className="section-pill">
            <Zap size={12} /> Live Flow Simulator
          </div>
          <h2 className="section-heading">
            Trace a single payment end to end
          </h2>
          <p className="section-sub">
            Pick any real Indian payment below and watch BudGi parse, balance, and update your runway in real time.
          </p>
        </motion.div>

        {/* Interactive Scenario Trigger Pills */}
        <div className="lf-triggers" role="tablist" aria-label="Simulate a payment">
          {SCENARIOS.map((sc, idx) => {
            const ScIcon = sc.icon;
            const active = idx === scenarioIdx;
            return (
              <motion.button
                key={sc.id}
                type="button"
                role="tab"
                aria-selected={active}
                className={`lf-trigger-pill ${active ? 'active' : ''}`}
                onClick={() => triggerScenario(idx)}
                whileHover={{ y: -2 }}
                whileTap={{ scale: 0.95 }}
              >
                <Icon3D icon={ScIcon} variant={sc.variant} size="xs" />
                <span>{sc.label}</span>
                {active && (
                  <motion.span
                    layoutId="lfTriggerGlow"
                    className="lf-trigger-ring"
                    transition={{ type: 'spring', stiffness: 360, damping: 28 }}
                  />
                )}
              </motion.button>
            );
          })}

          <button
            type="button"
            className="lf-replay-pill"
            onClick={replayFlow}
            title="Replay flow pulse"
            aria-label="Replay flow pulse"
          >
            <RotateCcw size={13} />
            <span>Replay</span>
          </button>
        </div>

        {/* Single Unified Compact Living Pipeline Stage */}
        <LaminarCard
          accent={scenario.amount > 0 ? 'emerald' : 'cyan'}
          className="lf-pipeline-card"
        >
          {/* Animated Horizontal Liquid Rail */}
          <div className="lf-rail-wrap">
            <div className="lf-rail-track" aria-hidden="true">
              <motion.div
                className="lf-rail-fill"
                animate={{ width: `${progressPct}%` }}
                transition={{ duration: 0.55, ease: [0.22, 1, 0.36, 1] }}
              />
              <motion.span
                key={`${scenario.id}-${runCount}-${activeStage}`}
                className="lf-rail-droplet"
                animate={{ left: `calc(${progressPct}% - 10px)` }}
                transition={{ type: 'spring', stiffness: 220, damping: 22 }}
              />
            </div>

            <div className="lf-stations">
              {STATIONS.map((st, idx) => {
                const isLit = idx <= activeStage;
                const isCurrent = idx === activeStage;
                return (
                  <button
                    key={st.id}
                    type="button"
                    className={`lf-station ${isLit ? 'lit' : ''} ${isCurrent ? 'current' : ''}`}
                    onClick={() => {
                      setIsAuto(false);
                      setActiveStage(idx);
                    }}
                  >
                    <motion.div
                      animate={{
                        scale: isCurrent ? 1.12 : 1,
                        y: isCurrent ? -4 : 0,
                      }}
                      transition={{ type: 'spring', stiffness: 360, damping: 22 }}
                    >
                      <Icon3D
                        icon={st.icon}
                        variant={isLit ? st.variant : 'slate'}
                        size="lg"
                      />
                    </motion.div>
                    <div className="lf-station-meta">
                      <span className="lf-st-step">{st.step}</span>
                      <strong>{st.name}</strong>
                      <small>{st.desc}</small>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Live Readout Strip — updates dynamically with the travelling pulse */}
          <div className="lf-readout">
            <AnimatePresence mode="wait">
              <motion.div
                key={`${scenario.id}-${activeStage}`}
                className="lf-readout-grid"
                initial={{ opacity: 0, filter: 'blur(6px)', y: 8 }}
                animate={{ opacity: 1, filter: 'blur(0px)', y: 0 }}
                exit={{ opacity: 0, filter: 'blur(6px)', y: -6 }}
                transition={{ duration: 0.28, ease: [0.22, 1, 0.36, 1] }}
              >
                {activeStage === 0 && (
                  <>
                    <div className="lf-ro-main">
                      <span className="lf-ro-k">INCOMING EVENT</span>
                      <div className="lf-ro-title">
                        <strong>{scenario.merchant}</strong>
                        <span className={`lf-ro-amt ${scenario.amount > 0 ? 'pos' : 'neg'}`}>
                          {scenario.amountText}
                        </span>
                      </div>
                      <p>{scenario.source}</p>
                    </div>
                    <div className="lf-ro-chip-col">
                      <span className="lf-ro-badge">
                        <Play size={11} fill="currentColor" /> Captured on-device
                      </span>
                    </div>
                  </>
                )}

                {activeStage === 1 && (
                  <>
                    <div className="lf-ro-main">
                      <span className="lf-ro-k">ON-DEVICE EXTRACTION</span>
                      <div className="lf-ro-title">
                        <strong>Categorized as {scenario.category}</strong>
                        <span className="lf-ro-mono">{scenario.latency}</span>
                      </div>
                      <p>Zero raw SMS text transmitted off your phone · 99.8% confidence</p>
                    </div>
                    <div className="lf-ro-chip-col">
                      <span className="lf-ro-badge">
                        <ShieldCheck size={12} /> Local Sandbox
                      </span>
                    </div>
                  </>
                )}

                {activeStage === 2 && (
                  <>
                    <div className="lf-ro-main">
                      <span className="lf-ro-k">ATOMIC DOUBLE-ENTRY</span>
                      <div className="lf-ro-pairs">
                        <span className="lf-pair pos">DR {scenario.debit}</span>
                        <ArrowRight size={13} className="lf-pair-arrow" />
                        <span className="lf-pair neg">CR {scenario.credit}</span>
                      </div>
                      <p>Integer-paisa invariant verified · 0.00% balance drift</p>
                    </div>
                    <div className="lf-ro-chip-col">
                      <span className="lf-ro-badge ok">Balanced</span>
                    </div>
                  </>
                )}

                {activeStage === 3 && (
                  <>
                    <div className="lf-ro-main">
                      <span className="lf-ro-k">UPDATED RUNWAY & COPILOT</span>
                      <div className="lf-ro-title">
                        <strong>Safe daily pace: {scenario.newDaily}</strong>
                        <span className="lf-ro-mono ok">Live</span>
                      </div>
                      <p>{scenario.copilotTip}</p>
                    </div>
                    <div className="lf-ro-chip-col">
                      <span className="lf-ro-badge ok">
                        <CheckCircle2 size={12} /> Updated
                      </span>
                    </div>
                  </>
                )}
              </motion.div>
            </AnimatePresence>
          </div>
        </LaminarCard>
      </div>
    </section>
  );
}
