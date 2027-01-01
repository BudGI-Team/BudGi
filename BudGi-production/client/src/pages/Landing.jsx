import { Link } from 'react-router-dom';
import {
  motion,
  AnimatePresence,
  useMotionValue,
  useSpring,
} from 'framer-motion';
import { useRef, useState, useEffect } from 'react';
import {
  Sun,
  Moon,
  ArrowRight,
  ArrowUpRight,
  TrendingUp,
  Bell,
  Check,
  Cpu,
  Zap,
  BarChart3,
  Globe,
  Mail,
  Rocket,
  ShieldCheck,
  Download,
  Shield,
  ChevronDown,
  Camera,
  Smartphone,
  Layout,
  PieChart,
  Code2,
  X,
  Play,
  Wifi,
  RotateCcw,
  Lock,
  Layers,
  Gauge,
} from '../lib/icons';
import BrandLogo from '../components/ui/BrandLogo';
import Icon3D from '../components/ui/Icon3D';
import LaminarCard from '../components/ui/LaminarCard';
import BudgiCardStack from '../components/ui/BudgiCardStack';
import HowItWorksPipeline from '../components/ui/HowItWorksPipeline';
import ModernFeatures from '../components/ui/ModernFeatures';
import DownloadModal from '../components/ui/DownloadModal';
import LedgerFlowCanvas from '../components/ui/LedgerFlowCanvas';
import useStore from '../store/useStore';
import budgiLogo from '../logo/budgi-logo-new.png';
import heroEditorialImg from '../assets/hero-editorial.jpg';
import toast from 'react-hot-toast';
import '../components/ui/PhoneMockup.css';
import '../components/ui/DownloadModal.css';
import './Landing.css';

const LAMINAR_EASE = [0.22, 1, 0.36, 1];

function MagneticBtn({ className = '', children, to, href, onClick, style, target }) {
  const ref = useRef(null);
  const x = useMotionValue(0);
  const y = useMotionValue(0);
  const springX = useSpring(x, { stiffness: 180, damping: 20 });
  const springY = useSpring(y, { stiffness: 180, damping: 20 });

  const handleMouseMove = (e) => {
    if (!ref.current) return;
    const r = ref.current.getBoundingClientRect();
    x.set((e.clientX - (r.left + r.width / 2)) * 0.24);
    y.set((e.clientY - (r.top + r.height / 2)) * 0.24);
  };
  const handleMouseLeave = () => {
    x.set(0);
    y.set(0);
  };

  const Tag = to ? Link : href ? 'a' : 'button';
  return (
    <motion.div
      style={{ x: springX, y: springY }}
      whileTap={{ scale: 0.96, transition: { type: 'spring', stiffness: 460, damping: 20 } }}
      className="magnetic-wrap"
    >
      <Tag
        ref={ref}
        to={to}
        href={href}
        onClick={onClick}
        target={target}
        rel={target === '_blank' ? 'noopener noreferrer' : undefined}
        className={`btn ${className}`}
        style={style}
        onMouseMove={handleMouseMove}
        onMouseLeave={handleMouseLeave}
      >
        {children}
      </Tag>
    </motion.div>
  );
}

const TRUST_ITEMS = [
  { icon: Lock, variant: 'cyan', label: 'AES-256 Encryption' },
  { icon: ShieldCheck, variant: 'emerald', label: 'On-Device SMS Parsing' },
  { icon: Layers, variant: 'slate', label: 'Double-Entry Ledger' },
  { icon: Zap, variant: 'amber', label: 'Sub-4ms Ingestion' },
  { icon: Shield, variant: 'cyan', label: 'Zero Data Sharing' },
];

const APP_FEATURES = [
  { icon: Cpu, variant: 'cyan', text: 'Real-time local sync' },
  { icon: Bell, variant: 'amber', text: 'Early overspend nudges' },
  { icon: Camera, variant: 'emerald', text: 'Receipt OCR scanning' },
  { icon: BarChart3, variant: 'cyan', text: 'Live velocity charts' },
  { icon: ShieldCheck, variant: 'emerald', text: 'Biometric lock' },
  { icon: Zap, variant: 'amber', text: 'One-tap quick log' },
];

const TESTIMONIALS = [
  {
    name: 'Rohit Verma',
    role: 'Startup Founder · Delhi',
    text: 'Tracking personal and business spend used to be chaos. BudGi separated every account with zero drift and saved me hours every week.',
    avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=96&h=96&fit=crop',
    saved: '₹15,600/mo',
    accent: 'cyan',
  },
  {
    name: 'Priya Sharma',
    role: 'Product Designer · Bengaluru',
    text: 'I used to wonder where my money went by the 20th. Now BudGi surfaces my safe daily pace by the 10th — calm and accurate.',
    avatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=96&h=96&fit=crop',
    saved: '₹11,400/mo',
    accent: 'emerald',
  },
  {
    name: 'Arjun Mehta',
    role: 'SDE II · Pune',
    text: 'BudGi warned me I would overshoot my dining envelope four days early — and it was spot on. Feels engineered, not guessed.',
    avatar: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=96&h=96&fit=crop',
    saved: '₹8,200/mo',
    accent: 'amber',
  },
];

const PLANS = [
  {
    name: 'Free',
    price: '₹0',
    period: '/forever',
    desc: 'Everything you need to start clean tracking.',
    features: ['100 transactions / month', 'Budget envelopes', 'Monthly overview', 'CSV export'],
    cta: 'Start for free',
    highlight: false,
    variant: 'slate',
    icon: Shield,
  },
  {
    name: 'Pro',
    price: '₹299',
    period: '/month',
    desc: 'Full automated clarity for everyday finances.',
    features: [
      'Unlimited transactions',
      'Private BudGi Copilot',
      'Runway & velocity forecasts',
      'Smart alerts & OCR receipts',
      'Priority support',
    ],
    cta: 'Try Pro free',
    highlight: true,
    variant: 'slate',
    icon: Gauge,
  },
  {
    name: 'Elite',
    price: '₹799',
    period: '/month',
    desc: 'Built for families and shared household spaces.',
    features: [
      'Everything in Pro',
      'Shared collaborative spaces',
      'Custom categories & rules',
      'Advanced export reports',
      'Dedicated onboarding',
    ],
    cta: 'Go Elite',
    highlight: false,
    variant: 'emerald',
    icon: Layers,
  },
];

const AVATARS = [
  'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=64&h=64&fit=crop',
  'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=64&h=64&fit=crop',
  'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=64&h=64&fit=crop',
  'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=64&h=64&fit=crop',
];

const MOBILE_NAV_ITEMS = [
  { id: 'how', label: 'How it works', sub: 'Living flow architecture', icon: Layout, variant: 'cyan' },
  { id: 'features', label: 'Core Engine', sub: 'Double-entry & zero-knowledge vault', icon: Code2, variant: 'emerald' },
  { id: 'mobile-app', label: 'Android App', sub: 'Interactive companion preview', icon: Smartphone, variant: 'amber' },
  { id: 'pricing', label: 'Pricing', sub: 'Simple transparent plans', icon: PieChart, variant: 'slate' },
];

const LEGAL_DOCS = {
  privacy: {
    title: 'Data Sovereignty & Privacy Policy',
    subtitle: 'Zero data sales. Local-first ledger caching with AES-256 encryption.',
    sections: [
      {
        heading: '1. Zero Data Monetization',
        body: 'We never sell, rent, or syndicate your financial records, merchant receipts, or cashflow histories to third-party ad brokers or credit bureaus. Your data remains strictly yours.',
      },
      {
        heading: '2. Cryptographic Security & Transit',
        body: 'All client-to-server traffic is mandated over TLS 1.3 with HSTS enabled. Tokens are cryptographically signed with short-lived JWTs and stored securely in protected storage.',
      },
      {
        heading: '3. Data Retention & Full Erasure',
        body: 'You maintain absolute right of erasure. Requesting account deactivation immediately flushes your database records and associated telemetry within 24 hours.',
      },
    ],
  },
  terms: {
    title: 'Terms of Service & Operational Guidelines',
    subtitle: 'Clear, transparent rules governing your use of the BudGi ledger application.',
    sections: [
      {
        heading: '1. Ledger Integrity',
        body: 'BudGi provides automated budgeting, categorisation, and predictive cashflow analytics based on user input and imported feeds. You are responsible for verifying personal financial decisions.',
      },
      {
        heading: '2. Fair Use & API Quotas',
        body: 'Automated scraping or abusive rate requests beyond nominal UI interactions are rate-limited to preserve system availability and deterministic latency.',
      },
      {
        heading: '3. Availability',
        body: 'We maintain redundant cloud infrastructure and notify users ahead of scheduled maintenance windows.',
      },
    ],
  },
  security: {
    title: 'Security Architecture & Hardening',
    subtitle: 'Engineered defense-in-depth across our web client, mobile apps, and backend APIs.',
    sections: [
      {
        heading: '1. Authentication & Token Lifecycle',
        body: 'Stateless JWT tokens with strict signature verification, entropy checks, and short expiry windows.',
      },
      {
        heading: '2. Isolation & Double-Entry Principles',
        body: 'Transactions are committed atomically, preventing balance drift and inconsistent ledger states.',
      },
      {
        heading: '3. Threat Modeling',
        body: 'Regular dependency audits, strict CORS policies, HTTP header hardening, and parameterized queries protect every endpoint.',
      },
    ],
  },
  cookies: {
    title: 'Session & Cookie Policy',
    subtitle: 'Minimal functional storage strictly required for auth and theme preference.',
    sections: [
      {
        heading: '1. Essential Storage Only',
        body: 'No cross-site tracking cookies, ad beacons, or fingerprinting scripts. Storage is strictly functional (theme and active session).',
      },
      {
        heading: '2. Local Storage & Cache',
        body: 'Client preferences and session tokens cache locally for instant startup and smooth theme transitions.',
      },
      {
        heading: '3. Granular Control',
        body: 'Logging out clears active session tokens and local application state immediately.',
      },
    ],
  },
};

const FAQ_ITEMS = [
  {
    num: '01',
    tag: 'Security',
    q: 'Is my financial data safe?',
    a: 'Yes. BudGi uses encrypted storage, strict JWT authentication, and rate-limited endpoints. We never sell or share your data with third parties.',
  },
  {
    num: '02',
    tag: 'Banking',
    q: 'Do I need to connect my bank login?',
    a: 'No bank passwords or open-banking credentials required. Use automatic SMS parsing on Android, CSV imports, or quick manual logging on the web.',
  },
  {
    num: '03',
    tag: 'Copilot',
    q: 'How does BudGi Copilot stay accurate?',
    a: 'Copilot reads your verified double-entry account totals and active budget limits before answering — so every number comes straight from your real ledger.',
  },
  {
    num: '04',
    tag: 'Export',
    q: 'Can I export my ledger anytime?',
    a: 'Yes. Even the Free plan includes clean CSV export, and Pro/Elite unlock richer export formats and full portability.',
  },
  {
    num: '05',
    tag: 'Pricing',
    q: 'What happens if I hit the Free plan limit?',
    a: 'Your existing history stays completely safe and readable. You can upgrade anytime or archive older transactions to keep going.',
  },
  {
    num: '06',
    tag: 'Offline',
    q: 'Does BudGi work offline on Android?',
    a: 'Yes. SMS capture and local ledger browsing work completely offline and sync cleanly when your connection returns.',
  },
];

export default function Landing() {
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const { theme, toggleTheme, token, user } = useStore();
  const isAuthenticated = Boolean(token && user);
  const isDark = theme === 'dark';
  const [legalModal, setLegalModal] = useState(null);
  const [showDownloadModal, setShowDownloadModal] = useState(false);
  const [isScrolled, setIsScrolled] = useState(false);

  const heroRef = useRef(null);

  useEffect(() => {
    document.body.style.overflow = isMenuOpen ? 'hidden' : '';
    return () => {
      document.body.style.overflow = '';
    };
  }, [isMenuOpen]);

  useEffect(() => {
    const onScroll = () => setIsScrolled(window.scrollY > 20);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  useEffect(() => {
    const handleHash = () => {
      const hash = window.location.hash.replace('#', '');
      if (hash && LEGAL_DOCS[hash]) setLegalModal(hash);
    };
    handleHash();
    window.addEventListener('hashchange', handleHash);
    return () => window.removeEventListener('hashchange', handleHash);
  }, []);

  return (
    <>
      <div className="landing">
        {/* ════════ NAVBAR ════════ */}
        <nav className={`landing-nav ${isScrolled ? 'scrolled' : ''}`}>
          <div className="landing-nav-inner">
            <Link
              to={isAuthenticated ? '/app/dashboard' : '/'}
              className="landing-brand-link"
              title={isAuthenticated ? 'Return to Dashboard' : 'BudGi Home'}
            >
              <BrandLogo className="landing-logo" />
            </Link>

            <div className="landing-nav-links">
              <a href="#how">How it works</a>
              <a href="#features">Engine</a>
              <a href="#mobile-app">App</a>
              <a href="#pricing">Pricing</a>
              <a href="#faq">FAQ</a>
            </div>

            <div className="landing-nav-actions">
              <motion.button
                className="nav-theme-btn"
                onClick={toggleTheme}
                aria-label="Toggle theme"
                whileTap={{ scale: 0.86 }}
              >
                <AnimatePresence mode="wait" initial={false}>
                  {isDark ? (
                    <motion.span
                      key="sun"
                      initial={{ rotate: -90, opacity: 0, scale: 0.5 }}
                      animate={{ rotate: 0, opacity: 1, scale: 1 }}
                      exit={{ rotate: 90, opacity: 0, scale: 0.5 }}
                      transition={{ duration: 0.22 }}
                    >
                      <Sun size={15} />
                    </motion.span>
                  ) : (
                    <motion.span
                      key="moon"
                      initial={{ rotate: 90, opacity: 0, scale: 0.5 }}
                      animate={{ rotate: 0, opacity: 1, scale: 1 }}
                      exit={{ rotate: -90, opacity: 0, scale: 0.5 }}
                      transition={{ duration: 0.22 }}
                    >
                      <Moon size={15} />
                    </motion.span>
                  )}
                </AnimatePresence>
              </motion.button>

              <button
                type="button"
                className="nav-link-btn hide-on-mobile"
                onClick={() => setShowDownloadModal(true)}
                style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}
              >
                <Smartphone size={14} />
                <span>Android</span>
              </button>

              {isAuthenticated ? (
                <MagneticBtn to="/app/dashboard" className="btn-primary nav-cta-btn hide-on-mobile">
                  Dashboard <ArrowRight size={14} />
                </MagneticBtn>
              ) : (
                <>
                  <Link to="/login" className="nav-link-btn hide-on-mobile">
                    Sign in
                  </Link>
                  <MagneticBtn to="/register" className="btn-primary nav-cta-btn hide-on-mobile">
                    Get started <ArrowRight size={14} />
                  </MagneticBtn>
                </>
              )}

              <motion.button
                className={`mobile-menu-btn ${isMenuOpen ? 'active' : ''}`}
                onClick={() => setIsMenuOpen(!isMenuOpen)}
                whileTap={{ scale: 0.9 }}
                aria-label="Toggle menu"
              >
                <div className="hamburger-box">
                  <div className="hamburger-inner" />
                </div>
              </motion.button>
            </div>
          </div>
        </nav>

        {/* Mobile Nav Overlay */}
        <AnimatePresence>
          {isMenuOpen && (
            <motion.div
              className="mobile-nav-overlay"
              initial={{ opacity: 0, clipPath: 'circle(0% at 92% 4%)' }}
              animate={{ opacity: 1, clipPath: 'circle(150% at 92% 4%)' }}
              exit={{ opacity: 0, clipPath: 'circle(0% at 92% 4%)' }}
              transition={{ duration: 0.55, ease: LAMINAR_EASE }}
            >
              <div className="mobile-nav-links">
                {MOBILE_NAV_ITEMS.map((item, i) => (
                  <motion.a
                    key={item.id}
                    href={`#${item.id}`}
                    onClick={() => setIsMenuOpen(false)}
                    className="mobile-nav-item"
                    initial={{ opacity: 0, x: 18 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: 0.08 + i * 0.06, duration: 0.4, ease: LAMINAR_EASE }}
                  >
                    <Icon3D icon={item.icon} variant={item.variant} size="md" />
                    <div className="mn-item-content">
                      <span className="mn-item-label">{item.label}</span>
                      <span className="mn-item-sub">{item.sub}</span>
                    </div>
                    <ArrowRight size={16} className="mn-item-arrow" />
                  </motion.a>
                ))}
              </div>
              <div className="mobile-nav-footer">
                <MagneticBtn
                  to={isAuthenticated ? '/app/dashboard' : '/register'}
                  className="btn-hero-primary mobile-nav-cta"
                >
                  {isAuthenticated ? 'Open Dashboard' : 'Get started free'} <ArrowUpRight size={18} />
                </MagneticBtn>
                <div className="mobile-nav-bottom-row">
                  <button className="mobile-theme-toggle" onClick={toggleTheme}>
                    {isDark ? <Sun size={16} /> : <Moon size={16} />}
                    <span>{isDark ? 'Light' : 'Dark'} mode</span>
                  </button>
                  <button
                    className="mobile-theme-toggle"
                    onClick={() => {
                      setIsMenuOpen(false);
                      setShowDownloadModal(true);
                    }}
                  >
                    <Download size={16} />
                    <span>Android APK</span>
                  </button>
                </div>
              </div>
            </motion.div>
          )}
        </AnimatePresence>

        {/* ════════ 1. CINEMATIC HERO (GPU-only motion · Zero scroll jitter) ════════ */}
        <section className="hero" ref={heroRef}>
          <div className="hero-art-layer" aria-hidden="true">
            <img
              src={heroEditorialImg}
              alt=""
              className="hero-cinema-img"
              decoding="async"
            />
            <span className="hero-cinema-beam" />
            <span className="hero-cinema-track t1" />
            <span className="hero-cinema-track t2" />
            <LedgerFlowCanvas variant="hero" className="hero-cinema-flow" />
          </div>
          <div className="hero-scrim" aria-hidden="true" />
          <div className="hero-aperture-vignette" aria-hidden="true" />

          <div className="hero-inner">
            <div className="hero-copy">
              <motion.div
                className="hero-eyebrow"
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.48, ease: LAMINAR_EASE }}
              >
                <span className="hero-live-pulse" aria-hidden="true" />
                BudGi · v3.1 · Web + Android
              </motion.div>

              <motion.h1
                className="hero-heading"
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.65, ease: LAMINAR_EASE }}
              >
                Money clarity,
                <br />
                <span>built like a ledger.</span>
              </motion.h1>

              <motion.p
                className="hero-sub"
                initial={{ opacity: 0, y: 14 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.55, delay: 0.1, ease: LAMINAR_EASE }}
              >
                Automatic UPI and SMS tracking, clear monthly budgets, and private cashflow projections across web and
                Android.
              </motion.p>

              <motion.div
                className="hero-cta-row"
                initial={{ opacity: 0, y: 12 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.48, delay: 0.18, ease: LAMINAR_EASE }}
              >
                <MagneticBtn
                  to={isAuthenticated ? '/app/dashboard' : '/register'}
                  className="btn-hero-primary"
                >
                  {isAuthenticated ? 'Open Dashboard' : 'Start for free'} <ArrowUpRight size={16} />
                </MagneticBtn>
                <MagneticBtn onClick={() => setShowDownloadModal(true)} className="btn-hero-ghost">
                  <AndroidSVG size={16} /> Android app
                </MagneticBtn>
              </motion.div>

              <div className="hero-proof-row">
                <div className="hero-avatars">
                  {AVATARS.map((url, i) => (
                    <img
                      key={url}
                      src={url}
                      alt="BudGi user"
                      className="hero-avatar-img"
                      style={{ marginLeft: i > 0 ? -8 : 0, zIndex: 4 - i }}
                    />
                  ))}
                </div>
                <div className="hero-proof-meta">
                  <span className="hero-proof-text">2,400+ users · Swiggy, Zomato, UPI &amp; Paytm</span>
                </div>
              </div>
            </div>

            <div className="hero-deck-col">
              <BudgiCardStack />
            </div>
          </div>

          <div className="hero-film-bar" aria-hidden="true">
            <div className="hero-film-bar-inner">
              <span>01 · ON-DEVICE SMS</span>
              <span>02 · DOUBLE-ENTRY LEDGER</span>
              <span>03 · WEB + ANDROID SYNC</span>
              <span className="hero-scroll-cue">
                SCROLL
                <i className="hero-scroll-line" />
              </span>
            </div>
          </div>
        </section>

        {/* ════════ 2. QUIET TRUST BAR ════════ */}
        <section className="trust-ribbon" aria-label="Security and architecture highlights">
          <div className="trust-ribbon-inner">
            {TRUST_ITEMS.map(({ icon, variant, label }, i) => (
              <motion.div
                key={label}
                className="trust-item"
                initial={{ opacity: 0, y: 10 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true, amount: 0.4 }}
                transition={{ duration: 0.4, delay: i * 0.05, ease: LAMINAR_EASE }}
              >
                <Icon3D icon={icon} variant={variant} size="xs" />
                <span>{label}</span>
              </motion.div>
            ))}
          </div>
        </section>

        {/* ════════ 3. COMPACT IMAGE-DRIVEN FEATURES ════════ */}
        <section className="section" id="features">
          <div className="section-inner">
            <motion.div
              className="section-header"
              initial={{ opacity: 0, y: 16 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.4 }}
              transition={{ duration: 0.48, ease: LAMINAR_EASE }}
            >
              <div className="section-pill">Product</div>
              <h2 className="section-heading">Everything in one calm workspace.</h2>
              <p className="section-sub">
                Real screens from BudGi — balanced totals, live budget pacing, and dedicated savings goals.
              </p>
            </motion.div>
          </div>
          <ModernFeatures />
        </section>

        {/* ════════ 4. INTERACTIVE LIVE FLOW ════════ */}
        <HowItWorksPipeline />

        {/* ════════ 5. ANDROID COMPANION ════════ */}
        <section className="section section-tinted" id="mobile-app">
          <div className="section-inner">
            <div className="split-showcase">
              <motion.div
                className="app-phone-wrap"
                initial={{ opacity: 0, y: 18 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true, amount: 0.25 }}
                transition={{ duration: 0.48, ease: LAMINAR_EASE }}
              >
                <PhoneMockup />
              </motion.div>

              <motion.div
                className="split-copy"
                initial={{ opacity: 0, y: 18 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true, amount: 0.3 }}
                transition={{ duration: 0.52, ease: LAMINAR_EASE }}
              >
                <div className="section-pill">Android App</div>
                <h2 className="section-heading">Tap to explore the mobile app.</h2>
                <p className="section-sub">
                  Local SMS parsing, receipt scanning, and instant sync with your web workspace. No bank passwords
                  shared.
                </p>

                <div className="app-feat-grid">
                  {APP_FEATURES.map(({ icon, variant, text }, idx) => (
                    <motion.div
                      key={text}
                      className="app-feat-plain"
                      initial={{ opacity: 0, x: -10 }}
                      whileInView={{ opacity: 1, x: 0 }}
                      viewport={{ once: true, amount: 0.4 }}
                      transition={{ duration: 0.38, delay: 0.08 + idx * 0.05, ease: LAMINAR_EASE }}
                      whileHover={{ x: 3, transition: { type: 'spring', stiffness: 360, damping: 24 } }}
                    >
                      <Icon3D icon={icon} variant={variant} size="sm" />
                      <span>{text}</span>
                    </motion.div>
                  ))}
                </div>

                <div className="app-dl-row">
                  <MagneticBtn
                    onClick={() => setShowDownloadModal(true)}
                    className="btn-hero-primary"
                    id="download-android-native-btn"
                  >
                    <PlayStoreSVG />
                    <span className="app-btn-stack">
                      <small>Native APK · v1.4.6</small>
                      <strong>Download Android App</strong>
                    </span>
                  </MagneticBtn>
                </div>
              </motion.div>
            </div>
          </div>
        </section>

        {/* ════════ 6. COMMUNITY PROOF ════════ */}
        <section className="section" id="testimonials">
          <div className="section-inner">
            <motion.div
              className="section-header"
              initial={{ opacity: 0, y: 16 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.4 }}
              transition={{ duration: 0.48, ease: LAMINAR_EASE }}
            >
              <div className="section-pill">Community</div>
              <h2 className="section-heading">Trusted by everyday savers.</h2>
            </motion.div>

            <div className="equal-grid-3">
              {TESTIMONIALS.map((t, i) => (
                <LaminarCard key={t.name} className="testi-card" delay={i * 0.07}>
                  <div className="testi-top">
                    <span className="testi-role-top">{t.role}</span>
                    <span className="testi-saved">{t.saved}</span>
                  </div>
                  <p className="testi-quote">&ldquo;{t.text}&rdquo;</p>
                  <div className="testi-author">
                    <img src={t.avatar} alt={t.name} className="testi-avatar" />
                    <strong>{t.name}</strong>
                  </div>
                </LaminarCard>
              ))}
            </div>

            <SavingsMetricsStrip />
          </div>
        </section>

        {/* ════════ 7. PRICING ════════ */}
        <section className="section section-tinted" id="pricing">
          <div className="section-inner">
            <motion.div
              className="section-header"
              initial={{ opacity: 0, y: 16 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.4 }}
              transition={{ duration: 0.48, ease: LAMINAR_EASE }}
            >
              <div className="section-pill">Pricing</div>
              <h2 className="section-heading">Simple plans. No surprises.</h2>
            </motion.div>

            <div className="equal-grid-3">
              {PLANS.map((plan, i) => (
                <LaminarCard
                  key={plan.name}
                  className={`plan-card ${plan.highlight ? 'plan-card-featured' : ''}`}
                  delay={i * 0.07}
                >
                  {plan.highlight && <span className="plan-sheen-bar" aria-hidden="true" />}
                  <div className="plan-head">
                    <span className="plan-name">{plan.name}</span>
                    {plan.highlight && <span className="plan-badge">Popular</span>}
                  </div>
                  <div className="plan-price">
                    {plan.price}
                    <span>{plan.period}</span>
                  </div>
                  <p className="plan-desc">{plan.desc}</p>
                  <ul className="plan-features">
                    {plan.features.map((f) => (
                      <li key={f}>
                        <Check size={14} className="check-icon" />
                        <span>{f}</span>
                      </li>
                    ))}
                  </ul>
                  <div className="plan-cta-wrap">
                    <MagneticBtn
                      to={`/register?plan=${plan.name.toLowerCase()}`}
                      className={plan.highlight ? 'btn-primary plan-btn' : 'btn-ghost plan-btn'}
                    >
                      {plan.cta}
                    </MagneticBtn>
                  </div>
                </LaminarCard>
              ))}
            </div>
          </div>
        </section>

        {/* ════════ 8. COMPACT 2-COLUMN FAQ ════════ */}
        <section className="faq-section" id="faq">
          <div className="section-inner">
            <div className="faq-top-bar">
              <div className="faq-heading-group">
                <div className="section-pill">FAQ</div>
                <h2 className="faq-heading">Common questions</h2>
              </div>
              <span className="faq-sub-inline">Quick answers before you start.</span>
            </div>
            <FAQSection />
          </div>
        </section>

        {/* ════════ 9. FULL-WIDTH BUDGI LOGO FINAL CTA ════════ */}
        <section className="cta-section" aria-label="Get started with BudGi">
          <div className="cta-logo-stage">
            {/* Full-bleed repeating seamless BudGi toucan mark pattern */}
            <div className="cta-logo-field" aria-hidden="true">
              <img src={budgiLogo} alt="" className="cta-emblem cta-emblem-lg" />
              <img src={budgiLogo} alt="" className="cta-emblem cta-emblem-mid" />
              <img src={budgiLogo} alt="" className="cta-emblem cta-emblem-sm" />
              <div className="cta-wordmark-bleed">
                <span>BudGi · BudGi · BudGi · BudGi</span>
                <span>BudGi · BudGi · BudGi · BudGi</span>
                <span>BudGi · BudGi · BudGi · BudGi</span>
              </div>
            </div>
            <div className="cta-logo-scrim" aria-hidden="true" />

            <motion.div
              className="section-inner cta-strip-inner"
              initial={{ opacity: 0, y: 14 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.4 }}
              transition={{ duration: 0.48, ease: LAMINAR_EASE }}
            >
              <div className="cta-strip-copy">
                <span className="cta-eyebrow">
                  <img src={budgiLogo} alt="" className="cta-mini-mark" />
                  Ready to switch
                </span>
                <h2 className="cta-strip-title">Track every rupee with calm precision.</h2>
                <p className="cta-strip-sub">
                  Free forever tier · No bank passwords · Full CSV export anytime.
                </p>
              </div>
              <div className="cta-strip-actions">
                <MagneticBtn
                  to={isAuthenticated ? '/app/dashboard' : '/register'}
                  className="btn-hero-primary"
                >
                  {isAuthenticated ? 'Open Dashboard' : 'Create free account'} <ArrowUpRight size={16} />
                </MagneticBtn>
                <MagneticBtn onClick={() => setShowDownloadModal(true)} className="btn-hero-ghost">
                  <AndroidSVG size={16} /> Android app
                </MagneticBtn>
              </div>
            </motion.div>
          </div>
        </section>

        {/* ════════ 12. FOOTER ════════ */}
        <footer className="landing-footer">
          <div className="footer-top">
            <div className="footer-inner-top">
              <div className="footer-brand">
                <BrandLogo size={26} className="landing-logo" />
                <p className="footer-tagline">
                  Your money, your control.
                  <br />
                  Built for India.
                </p>
                <div className="footer-social">
                  <a href="https://budgi.app" target="_blank" rel="noopener noreferrer" className="footer-social-btn" aria-label="Website">
                    <Globe size={16} />
                  </a>
                  <a href="https://twitter.com" target="_blank" rel="noopener noreferrer" className="footer-social-btn" aria-label="Updates">
                    <Rocket size={16} />
                  </a>
                  <a href="#pricing" className="footer-social-btn" aria-label="Pricing">
                    <TrendingUp size={16} />
                  </a>
                  <a href="mailto:hello@budgi.app" className="footer-social-btn" aria-label="Email">
                    <Mail size={16} />
                  </a>
                </div>
              </div>

              <div className="footer-col">
                <div className="footer-col-title">Product</div>
                <a href="#how">How it works</a>
                <a href="#features">Core Engine</a>
                <a href="#mobile-app">Android App</a>
                <a href="#pricing">Pricing</a>
              </div>

              <div className="footer-col">
                <div className="footer-col-title">Workspace</div>
                <Link to="/login">Sign in</Link>
                <Link to="/register">Create account</Link>
                <a href="#faq">FAQ</a>
                <a
                  href="#status"
                  onClick={(e) => {
                    e.preventDefault();
                    toast.success('All BudGi services operational — 99.98% uptime');
                  }}
                >
                  System Status
                </a>
              </div>

              <div className="footer-col">
                <div className="footer-col-title">Legal</div>
                <button className="footer-link-btn" onClick={() => setLegalModal('privacy')}>
                  Privacy Policy
                </button>
                <button className="footer-link-btn" onClick={() => setLegalModal('terms')}>
                  Terms of Service
                </button>
                <button className="footer-link-btn" onClick={() => setLegalModal('security')}>
                  Security Architecture
                </button>
                <button className="footer-link-btn" onClick={() => setLegalModal('cookies')}>
                  Session Policy
                </button>
              </div>
            </div>
          </div>

          <div className="footer-bottom">
            <div className="footer-bottom-inner">
              <span className="footer-copy">© {new Date().getFullYear()} BudGi. Engineered in India.</span>
              <div className="footer-bottom-right">
                <span className="footer-version">v3.1.0 Stable</span>
                <button className="footer-theme-btn" onClick={toggleTheme} aria-label="Toggle theme">
                  {isDark ? <Sun size={14} /> : <Moon size={14} />}
                  <span>{isDark ? 'Light mode' : 'Dark mode'}</span>
                </button>
              </div>
            </div>
          </div>
        </footer>
      </div>

      {/* Legal Modal */}
      <AnimatePresence>
        {legalModal && LEGAL_DOCS[legalModal] && (
          <motion.div
            className="legal-modal-backdrop"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={() => setLegalModal(null)}
          >
            <motion.div
              className="legal-modal"
              initial={{ opacity: 0, scale: 0.95, y: 16, filter: 'blur(6px)' }}
              animate={{ opacity: 1, scale: 1, y: 0, filter: 'blur(0px)' }}
              exit={{ opacity: 0, scale: 0.95, y: 16, filter: 'blur(6px)' }}
              transition={{ duration: 0.28, ease: LAMINAR_EASE }}
              onClick={(e) => e.stopPropagation()}
            >
              <div className="legal-modal-header">
                <div>
                  <span className="legal-modal-tag">LEGAL</span>
                  <h3 className="legal-modal-title">{LEGAL_DOCS[legalModal].title}</h3>
                  <p className="legal-modal-sub">{LEGAL_DOCS[legalModal].subtitle}</p>
                </div>
                <button className="legal-modal-close" onClick={() => setLegalModal(null)} aria-label="Close modal">
                  <X size={18} />
                </button>
              </div>
              <div className="legal-modal-body">
                {LEGAL_DOCS[legalModal].sections.map((sec) => (
                  <div key={sec.heading} className="legal-section-item">
                    <h4 className="legal-section-h">{sec.heading}</h4>
                    <p className="legal-section-p">{sec.body}</p>
                  </div>
                ))}
              </div>
              <div className="legal-modal-footer">
                <span className="legal-updated">BudGi Architecture Documentation</span>
                <button className="btn btn-primary" onClick={() => setLegalModal(null)}>
                  Close
                </button>
              </div>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      <DownloadModal isOpen={showDownloadModal} onClose={() => setShowDownloadModal(false)} />
    </>
  );
}

/* ─── Inline Savings Metrics Strip (Merged cleanly into Proof section) ─── */
function SavingsMetricsStrip() {
  const [count, setCount] = useState(0);
  const targetRef = useRef(null);
  const hasRun = useRef(false);

  useEffect(() => {
    const el = targetRef.current;
    if (!el) return;
    let rafId;
    const obs = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting && !hasRun.current) {
          hasRun.current = true;
          const target = 24_300_000;
          const duration = 2000;
          const start = performance.now();
          const raf = (now) => {
            const p = Math.min((now - start) / duration, 1);
            setCount(Math.round((1 - Math.pow(1 - p, 3)) * target));
            if (p < 1) rafId = requestAnimationFrame(raf);
          };
          rafId = requestAnimationFrame(raf);
        }
      },
      { threshold: 0.4 }
    );
    obs.observe(el);
    return () => {
      obs.disconnect();
      if (rafId) cancelAnimationFrame(rafId);
    };
  }, []);

  const fmtSaved = (n) => {
    if (n >= 10_000_000) return `₹${(n / 10_000_000).toFixed(1)} Cr`;
    if (n >= 100_000) return `₹${(n / 100_000).toFixed(1)} L`;
    return `₹${n.toLocaleString('en-IN')}`;
  };

  const stats = [
    { value: '2,400+', label: 'Active users' },
    { value: fmtSaved(count), label: 'Tracked & saved', live: true },
    { value: '91%', label: 'Forecast accuracy' },
    { value: '4.8 / 5', label: 'Community rating' },
  ];

  return (
    <LaminarCard className="proof-metrics-card">
      <div ref={targetRef} className="proof-metrics-grid">
        {stats.map((s) => (
          <div key={s.label} className="proof-metric">
            <strong className={s.live ? 'live' : ''}>{s.value}</strong>
            <span>{s.label}</span>
          </div>
        ))}
      </div>
    </LaminarCard>
  );
}

/* ─── Interactive Android Phone Mockup (Preserved & Theme-Synced) ─── */
const PHONE_SCREENS = {
  dashboard: { id: 'dashboard', label: 'Dashboard', dark: '/mockup/dark/dashboard.jpg', light: '/mockup/light/dashboard.jpg' },
  activity: { id: 'activity', label: 'Activity', dark: '/mockup/dark/activity.jpg', light: '/mockup/light/activity.jpg' },
  goals: { id: 'goals', label: 'Goals', dark: '/mockup/dark/goals.jpg', light: '/mockup/light/goals.jpg' },
  planner: { id: 'planner', label: 'Planner', dark: '/mockup/dark/planner.jpg', light: '/mockup/light/planner.jpg' },
  copilot: { id: 'copilot', label: 'Copilot', dark: '/mockup/dark/copilot.jpg', light: '/mockup/light/copilot.jpg' },
};
const PHONE_SPLASH = { dark: '/mockup/dark/splash.jpg', light: '/mockup/light/splash.jpg' };
const PHONE_TAB_KEYS = ['dashboard', 'activity', 'goals', 'planner', 'copilot'];

function PhoneMockup() {
  const globalTheme = useStore((s) => s.theme) || 'dark';
  const [phase, setPhase] = useState('standby');
  const [activeTab, setActiveTab] = useState('dashboard');
  const [ripples, setRipples] = useState([]);
  const [currentTime, setCurrentTime] = useState('');
  const splashTimerRef = useRef(null);

  useEffect(() => {
    const urls = [
      ...Object.values(PHONE_SPLASH),
      ...Object.values(PHONE_SCREENS).flatMap((s) => [s.dark, s.light]),
    ];
    urls.forEach((url) => {
      const img = new Image();
      img.src = url;
    });
  }, []);

  useEffect(() => {
    const update = () => {
      const now = new Date();
      setCurrentTime(`${now.getHours() % 12 || 12}:${String(now.getMinutes()).padStart(2, '0')}`);
    };
    update();
    const id = setInterval(update, 30000);
    return () => clearInterval(id);
  }, []);

  const launchApp = (tab = 'dashboard') => {
    if (splashTimerRef.current) clearTimeout(splashTimerRef.current);
    setActiveTab(tab);
    setPhase('splash');
    splashTimerRef.current = setTimeout(() => setPhase('app'), 1100);
  };

  const handleDeviceClick = () => {
    if (phase === 'standby') launchApp('dashboard');
    else if (phase === 'splash') {
      clearTimeout(splashTimerRef.current);
      setPhase('app');
    }
  };

  const switchTab = (tabKey, e) => {
    if (e) {
      e.stopPropagation();
      const rect = e.currentTarget.getBoundingClientRect();
      const id = Date.now();
      setRipples((prev) => [...prev, { id, x: e.clientX - rect.left, y: e.clientY - rect.top }]);
      setTimeout(() => setRipples((prev) => prev.filter((r) => r.id !== id)), 400);
    }
    if (phase !== 'app') launchApp(tabKey);
    else setActiveTab(tabKey);
  };

  const restartMockup = (e) => {
    if (e) e.stopPropagation();
    if (splashTimerRef.current) clearTimeout(splashTimerRef.current);
    setPhase('standby');
    setActiveTab('dashboard');
  };

  return (
    <div className="interactive-phone-container">
      <div
        className={`android-device-chassis theme-${globalTheme}`}
        onClick={handleDeviceClick}
        title={phase === 'standby' ? 'Click to open BudGi' : undefined}
      >
        <div className="device-btn-volume" />
        <div className="device-btn-power" onClick={restartMockup} title={phase === 'app' ? 'Restart demo' : undefined} />
        <div className="device-earpiece-slit" />

        <div className="android-device-screen">
          <div className="device-glass-sheen" />
          <div className="punchhole-camera" />

          {phase === 'standby' && (
            <div className="android-status-bar">
              <span className="status-time">{currentTime || '9:41'}</span>
              <div className="status-icons">
                <Wifi size={11} />
                <span>5G</span>
                <div className="status-battery">
                  <div className="status-battery-level" />
                </div>
              </div>
            </div>
          )}

          <AnimatePresence mode="wait">
            {phase === 'standby' && (
              <motion.div
                key={`standby-${globalTheme}`}
                className="mockup-standby-view"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                transition={{ duration: 0.2 }}
              >
                <div className="standby-app-icon-wrap">
                  <img src={budgiLogo} alt="BudGi" className="standby-app-icon" />
                </div>
                <div className="standby-app-name">BudGi</div>
                <div className="standby-app-tag">Native Android App</div>
                <div className="standby-tap-prompt">
                  <Play size={10} fill="currentColor" />
                  <span>Tap to open</span>
                </div>
              </motion.div>
            )}

            {phase === 'splash' && (
              <motion.div
                key={`splash-${globalTheme}`}
                className="mockup-splash-view"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                transition={{ duration: 0.22 }}
              >
                <img src={PHONE_SPLASH[globalTheme]} alt="BudGi Splash" className="mockup-screenshot-img" />
              </motion.div>
            )}

            {phase === 'app' && (
              <motion.div
                key={`${activeTab}-${globalTheme}`}
                className="mockup-screen-viewport"
                initial={{ opacity: 0.9 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0.9 }}
                transition={{ duration: 0.16 }}
              >
                <img
                  src={PHONE_SCREENS[activeTab][globalTheme]}
                  alt={`BudGi ${PHONE_SCREENS[activeTab].label}`}
                  className="mockup-screenshot-img"
                  draggable={false}
                />
                {activeTab === 'copilot' && (
                  <button
                    type="button"
                    className="mockup-top-back-hotspot"
                    onClick={(e) => switchTab('dashboard', e)}
                    aria-label="Back to Dashboard"
                  />
                )}
                <div className="mockup-bottom-hotspots">
                  {PHONE_TAB_KEYS.map((key) => (
                    <button
                      key={key}
                      type="button"
                      className="mockup-nav-hotspot"
                      onClick={(e) => switchTab(key, e)}
                      aria-label={PHONE_SCREENS[key].label}
                    />
                  ))}
                </div>
                {ripples.map((r) => (
                  <span key={r.id} className="mockup-touch-ripple" style={{ left: r.x, top: r.y }} />
                ))}
              </motion.div>
            )}
          </AnimatePresence>

          {phase === 'standby' && <div className="android-gesture-pill" />}
        </div>
      </div>

      {phase !== 'standby' && (
        <motion.button
          type="button"
          initial={{ opacity: 0, y: 6 }}
          animate={{ opacity: 1, y: 0 }}
          className="mockup-replay-btn"
          onClick={restartMockup}
        >
          <RotateCcw size={12} />
          <span>Restart Demo</span>
        </motion.button>
      )}
    </div>
  );
}

/* ─── Interactive Split FAQ Ledger (Zero-bloat, fixed compact height) ─── */
function FAQSection() {
  const [active, setActive] = useState(0);
  const safeIdx = active >= 0 && active < FAQ_ITEMS.length ? active : 0;
  const current = FAQ_ITEMS[safeIdx];

  return (
    <div className="faq-deck">
      {/* Desktop: Interactive Split Ledger Deck */}
      <div className="faq-deck-desktop">
        <div className="faq-index-list" role="tablist" aria-label="Frequently asked questions">
          {FAQ_ITEMS.map((item, i) => {
            const isSelected = safeIdx === i;
            return (
              <button
                key={item.num}
                type="button"
                role="tab"
                aria-selected={isSelected}
                className={`faq-index-row ${isSelected ? 'active' : ''}`}
                onClick={() => setActive(i)}
                onMouseEnter={() => setActive(i)}
              >
                {isSelected && (
                  <motion.span
                    layoutId="faqActiveRow"
                    className="faq-index-pill"
                    transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                  />
                )}
                <span className="faq-index-num">{item.num}</span>
                <span className="faq-index-q">{item.q}</span>
                <ArrowRight size={13} className="faq-index-arrow" />
              </button>
            );
          })}
        </div>

        <div className="faq-reader">
          <div className="faq-reader-top">
            <span className="faq-reader-tag">{current.tag}</span>
            <span className="faq-reader-count">
              {current.num} / 0{FAQ_ITEMS.length}
            </span>
          </div>

          <AnimatePresence mode="wait">
            <motion.div
              key={current.num}
              className="faq-reader-body"
              initial={{ opacity: 0, y: 8 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -6 }}
              transition={{ duration: 0.2, ease: LAMINAR_EASE }}
            >
              <h3 className="faq-reader-q">{current.q}</h3>
              <p className="faq-reader-a">{current.a}</p>
            </motion.div>
          </AnimatePresence>

          <div className="faq-reader-progress" aria-hidden="true">
            <motion.div
              className="faq-reader-bar"
              animate={{ width: `${((safeIdx + 1) / FAQ_ITEMS.length) * 100}%` }}
              transition={{ duration: 0.3, ease: LAMINAR_EASE }}
            />
          </div>
        </div>
      </div>

      {/* Mobile: Compact Numbered Accordion */}
      <div className="faq-mobile-acc">
        {FAQ_ITEMS.map((item, i) => {
          const isOpen = active === i;
          return (
            <div key={item.num} className={`faq-tile ${isOpen ? 'open' : ''}`}>
              <button
                type="button"
                className="faq-question"
                onClick={() => setActive(isOpen ? -1 : i)}
                aria-expanded={isOpen}
              >
                <span className="faq-m-left">
                  <span className="faq-index-num">{item.num}</span>
                  <span>{item.q}</span>
                </span>
                <motion.span
                  className="faq-chevron"
                  animate={{ rotate: isOpen ? 180 : 0 }}
                  transition={{ type: 'spring', stiffness: 360, damping: 24 }}
                >
                  <ChevronDown size={15} />
                </motion.span>
              </button>
              <AnimatePresence initial={false}>
                {isOpen && (
                  <motion.div
                    className="faq-answer"
                    initial={{ height: 0, opacity: 0 }}
                    animate={{ height: 'auto', opacity: 1 }}
                    exit={{ height: 0, opacity: 0 }}
                    transition={{ duration: 0.22, ease: LAMINAR_EASE }}
                  >
                    <p>{item.a}</p>
                  </motion.div>
                )}
              </AnimatePresence>
            </div>
          );
        })}
      </div>
    </div>
  );
}

function AndroidSVG({ size = 16, className }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="currentColor" className={className}>
      <path d="M17.6 9.48l1.84-3.18c.16-.31.04-.69-.26-.85-.29-.15-.65-.06-.83.22l-1.88 3.24c-2.86-1.21-6.08-1.21-8.94 0L5.65 5.67c-.19-.29-.58-.38-.87-.22-.28.15-.4.54-.22.85L6.4 9.48C3.3 11.25 1.28 14.44 1 18.25h22c-.28-3.81-2.3-7-5.4-8.77zM7 15.25c-.69 0-1.25-.56-1.25-1.25s.56-1.25 1.25-1.25 1.25.56 1.25 1.25-.56 1.25-1.25 1.25zm10 0c-.69 0-1.25-.56-1.25-1.25s.56-1.25 1.25-1.25 1.25.56 1.25 1.25-.56 1.25-1.25 1.25z" />
    </svg>
  );
}

function PlayStoreSVG() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
      <path d="M3.18 23.76c.28.15.6.19.91.11L14.6 12 3.09.13A1.1 1.1 0 0 0 3 .59v22.82c0 .12.06.23.18.35z" fill="#EA4335" />
      <path d="M18.71 15.5l-3.1-3.5 3.1-3.5 3.5 2.02a1.1 1.1 0 0 1 0 2.96L18.71 15.5z" fill="#FBBC04" />
      <path d="M14.6 12 3.09 23.87c.33.09.68.05.97-.11l13.17-7.59L14.6 12z" fill="#34A853" />
      <path d="M14.6 12 17.23 9.37 4.06.11A1.1 1.1 0 0 0 3.09.13L14.6 12z" fill="#4285F4" />
    </svg>
  );
}
