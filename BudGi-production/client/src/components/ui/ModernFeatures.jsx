import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Terminal,
  Cpu,
  Layers,
  ShieldCheck,
  Check,
  Copy,
  Database,
  Scale,
  FileCode,
} from '../../lib/icons';
import Icon3D from './Icon3D';
import LaminarCard from './LaminarCard';
import './ModernFeatures.css';

const TABS = [
  {
    id: 'parser',
    label: 'SMS Parser',
    tag: 'MODULE 01 · PARSER',
    icon: Terminal,
    variant: 'cyan',
    title: 'Sub-4ms Deterministic Parser',
    desc: 'Compiled regex automata extract merchant, amount, rail, and category on-device before any alert leaves your phone.',
    specs: [
      { label: 'Latency', val: '< 3.8ms' },
      { label: 'Rails', val: '40+ Banks' },
      { label: 'Privacy', val: 'On-Device' },
    ],
    codeTitle: 'raw_sms.txt -> parsed.json',
    code: `{
  "event": "transaction.parsed",
  "source": "HDFC_BANK_UPI_SMS",
  "extracted": {
    "merchant": "Swiggy",
    "amount": 549.00,
    "currency": "INR",
    "payment_rail": "UPI",
    "category": "Food & Dining",
    "confidence": 0.998
  },
  "execution_ms": 3.4
}`,
  },
  {
    id: 'ledger',
    label: 'Double-Entry Core',
    tag: 'MODULE 02 · LEDGER',
    icon: Layers,
    variant: 'emerald',
    title: 'Integer-Paisa Double-Entry Core',
    desc: 'Every debit matches an exact credit in atomic journal commits — zero floating-point drift, ever.',
    specs: [
      { label: 'Drift', val: '0.00%' },
      { label: 'Audit', val: 'Immutable' },
      { label: 'Math', val: 'Int-Paisa' },
    ],
    codeTitle: 'ledger_commit.sql',
    code: `BEGIN TRANSACTION;
  INSERT INTO ledger_entries (journal_id, account, debit, credit)
  VALUES
    ('jrn_891a', 'expenses:food_dining',   54900, 0),
    ('jrn_891a', 'assets:hdfc_savings',        0, 54900);

  -- Invariant: SUM(debit) - SUM(credit) === 0
COMMIT;`,
  },
  {
    id: 'vault',
    label: 'Zero-Knowledge Vault',
    tag: 'MODULE 03 · SECURITY',
    icon: ShieldCheck,
    variant: 'slate',
    title: 'PBKDF2 + AES-GCM-256 Vault',
    desc: 'Keys derive client-side from your secret and encrypt data before local SQLite storage or transit.',
    specs: [
      { label: 'Cipher', val: 'AES-256-GCM' },
      { label: 'KDF', val: '100k PBKDF2' },
      { label: 'Plaintext', val: 'Never sent' },
    ],
    codeTitle: 'crypto_vault.js',
    code: `const key = await crypto.subtle.deriveKey(
  { name: 'PBKDF2', salt, iterations: 100000, hash: 'SHA-256' },
  masterKeyMaterial,
  { name: 'AES-GCM', length: 256 },
  false,
  ['encrypt', 'decrypt']
);
const ciphertext = await crypto.subtle.encrypt(
  { name: 'AES-GCM', iv }, key, payload
);`,
  },
];

const PILLARS = [
  {
    icon: Database,
    variant: 'cyan',
    accent: 'cyan',
    title: 'Offline-First Storage',
    desc: 'Encrypted local cache keeps your ledger instant even without signal, syncing delta updates seamlessly.',
    stat: '100% Offline Ready',
  },
  {
    icon: Scale,
    variant: 'emerald',
    accent: 'emerald',
    title: 'Balanced Invariants',
    desc: 'Every write validates exact debit/credit parity — zero phantom totals or rounding drift.',
    stat: 'Zero-Drift Math',
  },
  {
    icon: Cpu,
    variant: 'amber',
    accent: 'amber',
    title: 'Local Speed',
    desc: 'Deterministic tokenization runs in under 4 milliseconds without waiting on remote cloud queues.',
    stat: '< 4ms Parse Time',
  },
  {
    icon: FileCode,
    variant: 'slate',
    accent: 'neutral',
    title: 'Open Data Export',
    desc: 'Full ownership of your financial history with clean one-click CSV and JSON exports anytime.',
    stat: 'Zero Lock-In',
  },
];

export default function ModernFeatures() {
  const [activeTab, setActiveTab] = useState(TABS[0].id);
  const [copied, setCopied] = useState(false);

  const current = TABS.find((t) => t.id === activeTab) || TABS[0];

  const handleCopy = () => {
    navigator.clipboard?.writeText(current.code);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div className="core-container">
      {/* ── Balanced 4-Pillar Equal-Height Grid ── */}
      <div className="core-pillars-grid">
        {PILLARS.map((p, idx) => (
          <LaminarCard key={p.title} accent={p.accent} className="core-pillar-card" delay={idx * 0.06}>
            <Icon3D icon={p.icon} variant={p.variant} size="md" />
            <h3 className="core-pillar-title">{p.title}</h3>
            <p className="core-pillar-desc">{p.desc}</p>
            <div className="core-pillar-stat">
              <code>{p.stat}</code>
            </div>
          </LaminarCard>
        ))}
      </div>

      {/* ── Compact Refractive Core Inspector ── */}
      <div className="core-tabs" role="tablist" aria-label="Core engine modules">
        {TABS.map((tab) => {
          const Icon = tab.icon;
          const isActive = tab.id === activeTab;
          return (
            <button
              key={tab.id}
              type="button"
              role="tab"
              aria-selected={isActive}
              className={`core-tab-btn ${isActive ? 'active' : ''}`}
              onClick={() => setActiveTab(tab.id)}
            >
              <Icon size={14} />
              <span>{tab.label}</span>
              {isActive && (
                <motion.span
                  layoutId="coreTabIndicator"
                  className="core-tab-indicator"
                  transition={{ type: 'spring', stiffness: 360, damping: 28 }}
                />
              )}
            </button>
          );
        })}
      </div>

      <LaminarCard accent="cyan" className="core-console">
        <AnimatePresence mode="wait">
          <motion.div
            key={current.id}
            className="core-console-grid"
            initial={{ opacity: 0, filter: 'blur(6px)', y: 10 }}
            animate={{ opacity: 1, filter: 'blur(0px)', y: 0 }}
            exit={{ opacity: 0, filter: 'blur(6px)', y: -8 }}
            transition={{ duration: 0.28, ease: [0.22, 1, 0.36, 1] }}
          >
            <div className="core-spec-col">
              <div className="core-spec-head">
                <Icon3D icon={current.icon} variant={current.variant} size="sm" />
                <code>{current.tag}</code>
              </div>
              <h3 className="core-spec-title">{current.title}</h3>
              <p className="core-spec-desc">{current.desc}</p>
              <div className="core-metrics">
                {current.specs.map((s) => (
                  <div key={s.label} className="core-metric">
                    <span>{s.label}</span>
                    <strong>{s.val}</strong>
                  </div>
                ))}
              </div>
            </div>

            <div className="core-code-col">
              <div className="core-code-head">
                <code>{current.codeTitle}</code>
                <button
                  type="button"
                  className="core-copy-btn"
                  onClick={handleCopy}
                  aria-label="Copy snippet"
                >
                  {copied ? <Check size={12} /> : <Copy size={12} />}
                  <span>{copied ? 'Copied' : 'Copy'}</span>
                </button>
              </div>
              <pre className="core-code-pre">
                <code>{current.code}</code>
              </pre>
            </div>
          </motion.div>
        </AnimatePresence>
      </LaminarCard>
    </div>
  );
}
