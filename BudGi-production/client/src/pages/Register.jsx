import { useState, useRef, useEffect, useCallback } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import {
  User,
  ArrowRight,
  Shield,
  AlertCircle,
  Sun,
  Moon,
  Check,
  KeyRound,
  Smartphone,
  LayoutDashboard,
} from '../lib/icons';
import BrandLogo from '../components/ui/BrandLogo';
import Icon3D from '../components/ui/Icon3D';
import LedgerFlowCanvas from '../components/ui/LedgerFlowCanvas';
import PhoneVerificationModal from '../components/auth/PhoneVerificationModal';
import { authApi } from '../lib/api';
import useStore from '../store/useStore';
import toast from 'react-hot-toast';
import './Auth.css';

const EASE_LAMINAR = [0.22, 1, 0.36, 1];

export default function Register() {
  const navigate = useNavigate();
  const { setAuth, theme, toggleTheme } = useStore();
  const isDark = theme === 'dark';

  const [step, setStep] = useState('phone'); // 'phone' | 'otp'
  const [form, setForm] = useState({ name: '', phone: '', username: '' });
  const [digits, setDigits] = useState(['', '', '', '', '', '']);
  const [countdown, setCountdown] = useState(60);
  const [canResend, setCanResend] = useState(false);
  const [isSending, setIsSending] = useState(false);
  const [isVerifying, setIsVerifying] = useState(false);
  const [isLaunching, setIsLaunching] = useState(false);
  const [launchName, setLaunchName] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [errorKey, setErrorKey] = useState(0);
  const [verificationModal, setVerificationModal] = useState({
    isOpen: false,
    preAuthToken: null,
    user: null,
  });

  const googleBtnRef = useRef(null);
  const digitRefs = useRef([]);
  const launchTimerRef = useRef(null);

  useEffect(() => {
    return () => {
      if (launchTimerRef.current) clearTimeout(launchTimerRef.current);
    };
  }, []);

  useEffect(() => {
    if (step !== 'otp' || canResend) return;
    const t = setInterval(() => {
      setCountdown((prev) => {
        if (prev <= 1) {
          clearInterval(t);
          setCanResend(true);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(t);
  }, [step, canResend]);

  const showError = useCallback((msg) => {
    setErrorMessage(msg);
    setErrorKey((k) => k + 1);
  }, []);

  const triggerLaunch = useCallback(
    (authUser, token, refreshToken, targetRoute = '/onboarding') => {
      setLaunchName(authUser.name?.split(' ')[0] || '');
      setIsLaunching(true);
      if (refreshToken) {
        localStorage.setItem('budgi_refresh_token', refreshToken);
      }
      launchTimerRef.current = setTimeout(() => {
        setAuth(authUser, token);
        navigate(targetRoute);
      }, 720);
    },
    [navigate, setAuth]
  );

  const handleGoogleResponse = useCallback(
    async (response) => {
      if (!response?.credential) return;
      setErrorMessage('');
      try {
        const res = await authApi.googleAuth(response.credential);
        const data = res?.data || res;

        if (data?.requiresPhoneVerification && data?.preAuthToken) {
          setVerificationModal({
            isOpen: true,
            preAuthToken: data.preAuthToken,
            user: data.user,
          });
          toast('Google account linked. Please verify your phone number to finish registration.');
          return;
        }

        if (data?.token && data?.user) {
          triggerLaunch(data.user, data.token, data.refreshToken, '/app/dashboard');
        }
      } catch (err) {
        showError(err.userMessage || 'Google Sign-Up failed. Please try again.');
        toast.error(err.userMessage || 'Google Sign-Up failed');
      }
    },
    [showError, triggerLaunch]
  );

  const handleModalVerified = ({ token, refreshToken, user: authUser }) => {
    setVerificationModal({ isOpen: false, preAuthToken: null, user: null });
    triggerLaunch(authUser, token, refreshToken, authUser.onboarded ? '/app/dashboard' : '/onboarding');
  };

  useEffect(() => {
    const clientId =
      import.meta.env.VITE_GOOGLE_CLIENT_ID ||
      '257509947874-sbr1d7ev97clthmsh5jdc3ajtaqc3q8b.apps.googleusercontent.com';

    const renderGsi = () => {
      if (window.google?.accounts?.id && googleBtnRef.current) {
        try {
          googleBtnRef.current.innerHTML = '';
          window.google.accounts.id.initialize({
            client_id: clientId,
            callback: handleGoogleResponse,
          });
          const containerW = googleBtnRef.current.parentElement?.clientWidth || 340;
          const btnWidth = Math.min(340, Math.max(220, containerW));
          window.google.accounts.id.renderButton(googleBtnRef.current, {
            theme: isDark ? 'filled_black' : 'outline',
            size: 'large',
            text: 'signup_with',
            shape: 'rectangular',
            width: btnWidth,
          });
        } catch (e) {
          console.warn('GIS render error:', e);
        }
      }
    };

    if (window.google?.accounts?.id) {
      renderGsi();
    } else {
      const interval = setInterval(() => {
        if (window.google?.accounts?.id) {
          renderGsi();
          clearInterval(interval);
        }
      }, 300);
      return () => clearInterval(interval);
    }
  }, [handleGoogleResponse, isDark, step]);

  const handleInputChange = (e) => {
    setErrorMessage('');
    const { name, value } = e.target;
    if (name === 'phone') {
      setForm((p) => ({ ...p, phone: value.replace(/\D/g, '').slice(0, 10) }));
    } else {
      setForm((p) => ({ ...p, [name]: value }));
    }
  };

  const handleSendOtp = async (e) => {
    e?.preventDefault();
    setErrorMessage('');
    if (!form.name || form.name.trim().length < 2) {
      showError('Please enter your full name.');
      return;
    }
    const cleanPhone = form.phone.replace(/\D/g, '');
    if (cleanPhone.length !== 10) {
      showError('Please enter a valid 10-digit mobile number.');
      return;
    }

    const fullPhone = `+91${cleanPhone}`;
    setIsSending(true);

    try {
      const res = await authApi.phoneRegisterRequest({
        phone: fullPhone,
        name: form.name.trim(),
        username: form.username ? form.username.trim() : undefined,
      });
      toast.success(res.message || `Verification code sent to ${fullPhone}`);
      setStep('otp');
      setCountdown(60);
      setCanResend(false);
      setTimeout(() => digitRefs.current[0]?.focus(), 180);
    } catch (err) {
      const msg = err.userMessage || err.message || 'Failed to send verification SMS.';
      showError(msg);
      toast.error(msg);
    } finally {
      setIsSending(false);
    }
  };

  const handleDigitChange = (index, value) => {
    const char = value.slice(-1);
    if (char && !/^\d+$/.test(char)) return;
    const newDigits = [...digits];
    newDigits[index] = char;
    setDigits(newDigits);
    setErrorMessage('');
    if (char && index < 5) digitRefs.current[index + 1]?.focus();
    if (newDigits.every((d) => d !== '') && char) handleVerifyOtp(newDigits.join(''));
  };

  const handleKeyDown = (index, e) => {
    if (e.key === 'Backspace' && !digits[index] && index > 0) {
      digitRefs.current[index - 1]?.focus();
    }
  };

  const handlePaste = (e) => {
    e.preventDefault();
    const pasted = e.clipboardData.getData('text').replace(/\D/g, '').slice(0, 6);
    if (!pasted) return;
    const newDigits = [...digits];
    for (let i = 0; i < 6; i++) newDigits[i] = pasted[i] || '';
    setDigits(newDigits);
    digitRefs.current[Math.min(pasted.length, 5)]?.focus();
    if (pasted.length === 6) handleVerifyOtp(pasted);
  };

  const handleVerifyOtp = async (codeToSubmit) => {
    const otp = codeToSubmit || digits.join('');
    if (otp.length !== 6) {
      showError('Please enter the full 6-digit verification code.');
      return;
    }

    setIsVerifying(true);
    setErrorMessage('');

    try {
      const cleanPhone = form.phone.replace(/\D/g, '');
      const res = await authApi.phoneRegisterVerify({
        phone: `+91${cleanPhone}`,
        otp,
        name: form.name.trim(),
        username: form.username ? form.username.trim() : undefined,
      });
      const { token, refreshToken, user: authUser } = res.data || res;
      if (!token || !authUser) {
        throw new Error('Registration completed but session token missing.');
      }
      triggerLaunch(authUser, token, refreshToken, '/onboarding');
    } catch (err) {
      showError(err.userMessage || err.message || 'Verification failed. Please retry.');
      toast.error(err.userMessage || 'Verification failed');
      setDigits(['', '', '', '', '', '']);
      setTimeout(() => digitRefs.current[0]?.focus(), 80);
    } finally {
      setIsVerifying(false);
    }
  };

  const identityReady = form.name.trim().length >= 2 && form.phone.length === 10;
  const currentStage = isLaunching ? 3 : step === 'otp' ? 1 : identityReady ? 1 : 0;
  const progressPct = isLaunching ? 100 : step === 'otp' ? 68 : identityReady ? 38 : 16;

  const HANDSHAKE = [
    { id: 'id', icon: Smartphone, title: '01 Profile', desc: 'Name, mobile number, or Google' },
    { id: 'otp', icon: KeyRound, title: '02 Verify Phone', desc: 'One-time 6-digit SMS code' },
    { id: 'sess', icon: LayoutDashboard, title: '03 Setup Ledger', desc: 'Currency, goals, and workspace' },
  ];

  return (
    <div className={`auth-page ${isLaunching ? 'is-launching' : ''}`}>
      <div className="auth-bg">
        <LedgerFlowCanvas variant="auth" />
        <div className="auth-art-scrim" />
      </div>

      <motion.button
        type="button"
        className="auth-theme-float"
        onClick={toggleTheme}
        aria-label="Toggle theme"
        whileTap={{ scale: 0.9 }}
      >
        {isDark ? <Sun size={15} /> : <Moon size={15} />}
      </motion.button>

      <motion.div
        className="auth-left-panel"
        initial={{ opacity: 0, x: -16 }}
        animate={{ opacity: 1, x: 0 }}
        transition={{ duration: 0.55, ease: EASE_LAMINAR }}
      >
        <Link to="/" className="auth-brand-logo">
          <BrandLogo size={30} text="BudGi" />
        </Link>
        <h2 className="auth-tagline">
          Set up your
          <br />
          <span className="gradient-text">private workspace.</span>
        </h2>
        <p className="auth-tagline-sub">
          Verify once via phone OTP or Google. No bank passwords required, and export anytime.
        </p>

        <div className="auth-handshake">
          {HANDSHAKE.map((item, idx) => {
            const done = idx < currentStage || (idx === 0 && identityReady) || isLaunching;
            const active = idx === currentStage && !isLaunching;
            return (
              <div key={item.id} className={`hs-row ${done ? 'done' : ''} ${active ? 'active' : ''}`}>
                <Icon3D icon={done ? Check : item.icon} variant={done ? 'emerald' : 'slate'} size="sm" />
                <div className="hs-copy">
                  <strong>{item.title}</strong>
                  <span>{item.desc}</span>
                </div>
                <span className={`hs-dot ${done ? 'done' : active ? 'active' : ''}`} />
              </div>
            );
          })}
        </div>
      </motion.div>

      <div className="auth-right-panel">
        <motion.div
          className="auth-card"
          initial={{ opacity: 0, y: 18, scale: 0.975 }}
          animate={{ opacity: 1, y: 0, scale: 1 }}
          transition={{ duration: 0.48, ease: EASE_LAMINAR }}
        >
          <div className="auth-progress-rail" aria-hidden="true">
            <motion.div
              className="auth-progress-fill"
              animate={{ width: `${progressPct}%` }}
              transition={{ duration: 0.45, ease: EASE_LAMINAR }}
            />
          </div>

          <AnimatePresence mode="wait">
            {isLaunching ? (
              <motion.div
                key="launch"
                className="auth-launch-view"
                initial={{ opacity: 0, scale: 0.94, filter: 'blur(6px)' }}
                animate={{ opacity: 1, scale: 1, filter: 'blur(0px)' }}
                transition={{ duration: 0.36, ease: EASE_LAMINAR }}
              >
                <div className="auth-launch-ring">
                  <svg viewBox="0 0 56 56" width="56" height="56" fill="none">
                    <motion.circle
                      cx="28"
                      cy="28"
                      r="25"
                      stroke="var(--green)"
                      strokeWidth="2.5"
                      initial={{ pathLength: 0 }}
                      animate={{ pathLength: 1 }}
                      transition={{ duration: 0.42, ease: EASE_LAMINAR }}
                    />
                    <motion.path
                      d="M17 29l7 7 15-15"
                      stroke="var(--green)"
                      strokeWidth="3"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      initial={{ pathLength: 0 }}
                      animate={{ pathLength: 1 }}
                      transition={{ duration: 0.32, delay: 0.18, ease: EASE_LAMINAR }}
                    />
                  </svg>
                </div>
                <h3>{launchName ? `Welcome to BudGi, ${launchName}` : 'Account created'}</h3>
                <p>Preparing your workspace…</p>
                <div className="auth-launch-bar">
                  <motion.div
                    initial={{ scaleX: 0 }}
                    animate={{ scaleX: 1 }}
                    transition={{ duration: 0.65, ease: EASE_LAMINAR }}
                  />
                </div>
              </motion.div>
            ) : (
              <motion.div
                key="form-shell"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0, scale: 0.96, filter: 'blur(6px)' }}
                transition={{ duration: 0.24 }}
              >
                <Link to="/" className="auth-logo-mobile">
                  <BrandLogo size={26} text="BudGi" />
                </Link>

                <div className="auth-header">
                  <h1 className="auth-title">
                    {step === 'phone' ? 'Create your account' : 'Enter verification code'}
                  </h1>
                  <p className="auth-sub">
                    {step === 'phone'
                      ? 'Start free with Google or your mobile number.'
                      : `6-digit code sent to +91 ${form.phone}`}
                  </p>
                </div>

                <AnimatePresence mode="wait">
                  {errorMessage && (
                    <motion.div
                      key={errorKey}
                      className="auth-alert-error"
                      role="alert"
                      initial={{ opacity: 0, x: -6 }}
                      animate={{ opacity: 1, x: [0, -6, 6, -3, 3, 0] }}
                      exit={{ opacity: 0, height: 0 }}
                      transition={{ duration: 0.35 }}
                    >
                      <AlertCircle size={15} style={{ flexShrink: 0 }} />
                      <span>{errorMessage}</span>
                    </motion.div>
                  )}
                </AnimatePresence>

                <AnimatePresence mode="wait">
                  {step === 'phone' ? (
                    <motion.div
                      key="reg-form"
                      initial={{ opacity: 0, x: -12, filter: 'blur(4px)' }}
                      animate={{ opacity: 1, x: 0, filter: 'blur(0px)' }}
                      exit={{ opacity: 0, x: 12, filter: 'blur(4px)' }}
                      transition={{ duration: 0.24, ease: EASE_LAMINAR }}
                    >
                      <div className="auth-google-wrapper">
                        <div ref={googleBtnRef} />
                      </div>

                      <div className="auth-divider">
                        <div className="auth-divider-line" />
                        <span>or</span>
                        <div className="auth-divider-line" />
                      </div>

                      <form className="auth-form" onSubmit={handleSendOtp}>
                        <div className="auth-field">
                          <label className="auth-label">Full name</label>
                          <div className="auth-input-wrap">
                            <User size={15} className="auth-input-icon" />
                            <input
                              className="auth-input"
                              type="text"
                              name="name"
                              value={form.name}
                              onChange={handleInputChange}
                              placeholder="Rahul Sharma"
                              required
                              autoComplete="name"
                              autoFocus
                            />
                          </div>
                        </div>

                        <div className="auth-field">
                          <label className="auth-label">Mobile number</label>
                          <div className="auth-phone-row">
                            <span className="auth-phone-prefix">+91</span>
                            <input
                              className="auth-phone-input"
                              type="tel"
                              name="phone"
                              placeholder="98765 43210"
                              value={form.phone}
                              onChange={handleInputChange}
                              required
                            />
                          </div>
                        </div>

                        <div className="auth-field">
                          <label className="auth-label">
                            Username <span style={{ opacity: 0.55, fontWeight: 400 }}>(optional)</span>
                          </label>
                          <div className="auth-input-wrap">
                            <span style={{ position: 'absolute', left: 15, color: 'var(--text-muted)', fontSize: 13 }}>@</span>
                            <input
                              className="auth-input"
                              style={{ paddingLeft: 34 }}
                              type="text"
                              name="username"
                              value={form.username}
                              onChange={handleInputChange}
                              placeholder="rahul_sharma"
                              autoComplete="username"
                            />
                          </div>
                        </div>

                        <motion.button
                          type="submit"
                          className={`auth-submit ${isSending ? 'is-loading is-btn-loading' : ''}`}
                          disabled={isSending || form.phone.length < 10 || !form.name.trim()}
                          whileTap={!isSending && identityReady ? { scale: 0.985 } : {}}
                        >
                          {isSending ? (
                            <span className="auth-btn-loader-wrap">
                              <span className="ui-btn-spinner" />
                              <span>Sending code…</span>
                            </span>
                          ) : (
                            <>
                              <span>Continue</span>
                              <ArrowRight size={15} />
                            </>
                          )}
                        </motion.button>
                      </form>
                    </motion.div>
                  ) : (
                    <motion.div
                      key="reg-otp"
                      initial={{ opacity: 0, x: 16, filter: 'blur(4px)' }}
                      animate={{ opacity: 1, x: 0, filter: 'blur(0px)' }}
                      exit={{ opacity: 0, x: -16, filter: 'blur(4px)' }}
                      transition={{ duration: 0.28, ease: EASE_LAMINAR }}
                    >
                      <div className="auth-digits-container" onPaste={handlePaste}>
                        {digits.map((digit, index) => (
                          <motion.input
                            key={index}
                            ref={(el) => (digitRefs.current[index] = el)}
                            type="text"
                            inputMode="numeric"
                            maxLength={1}
                            value={digit}
                            onChange={(e) => handleDigitChange(index, e.target.value)}
                            onKeyDown={(e) => handleKeyDown(index, e)}
                            className={`auth-digit-box ${digit ? 'filled' : ''}`}
                            animate={digit ? { scale: [1, 1.09, 1] } : { scale: 1 }}
                            transition={{ duration: 0.2 }}
                          />
                        ))}
                      </div>

                      <motion.button
                        type="button"
                        className={`auth-submit ${isVerifying ? 'is-loading is-btn-loading' : ''}`}
                        onClick={() => handleVerifyOtp()}
                        disabled={isVerifying || digits.some((d) => !d)}
                        whileTap={!isVerifying && digits.every((d) => d) ? { scale: 0.985 } : {}}
                      >
                        {isVerifying ? (
                          <span className="auth-btn-loader-wrap">
                            <span className="ui-btn-spinner" />
                            <span>Creating account…</span>
                          </span>
                        ) : (
                          <>
                            <span>Verify &amp; create account</span>
                            <ArrowRight size={15} />
                          </>
                        )}
                      </motion.button>

                      <div className="auth-otp-meta-row">
                        {canResend ? (
                          <button
                            type="button"
                            className="auth-resend-btn"
                            onClick={handleSendOtp}
                            disabled={isSending}
                          >
                            {isSending ? 'Resending…' : 'Resend code'}
                          </button>
                        ) : (
                          <span className="auth-resend-timer">Resend in {countdown}s</span>
                        )}
                        <button
                          type="button"
                          className="auth-change-link"
                          onClick={() => {
                            setStep('phone');
                            setDigits(['', '', '', '', '', '']);
                            setErrorMessage('');
                          }}
                        >
                          Change number
                        </button>
                      </div>
                    </motion.div>
                  )}
                </AnimatePresence>

                <p className="auth-terms">
                  By signing up, you agree to the{' '}
                  <a href="/#terms" target="_blank" rel="noopener noreferrer">Terms</a> and{' '}
                  <a href="/#privacy" target="_blank" rel="noopener noreferrer">Privacy Policy</a>.
                </p>

                <div className="auth-card-foot">
                  <p className="auth-footer-text">
                    Already have an account? <Link to="/login">Sign in</Link>
                  </p>
                  <span className="auth-trust-inline">
                    <Shield size={11} /> TLS 1.3 · Encrypted session
                  </span>
                </div>
              </motion.div>
            )}
          </AnimatePresence>
        </motion.div>
      </div>

      <PhoneVerificationModal
        isOpen={verificationModal.isOpen}
        onClose={() => setVerificationModal({ isOpen: false, preAuthToken: null, user: null })}
        preAuthToken={verificationModal.preAuthToken}
        _user={verificationModal.user}
        onVerified={handleModalVerified}
      />
    </div>
  );
}
