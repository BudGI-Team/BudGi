import { useState, useEffect, useCallback } from 'react';
import { createPortal } from 'react-dom';
import { motion, AnimatePresence } from 'framer-motion';
import {
  User,
  Globe,
  Shield,
  Check,
  LogOut,
  Download,
  Trash2,
  X,
  Crown,
  Camera,
  Flame,
  Database,
  Mail,
  Smartphone,
  Target,
  Sun,
  Moon,
  ArrowRight,
  AlertTriangle,
  CheckCircle2,
} from '../lib/icons';
import { useNavigate } from 'react-router-dom';
import { useUpdateProfile } from '../hooks/useAuth';
import { transactionsApi, authApi } from '../lib/api';
import { BITMOJIS } from '../lib/constants';
import useStore from '../store/useStore';
import toast from 'react-hot-toast';
import './Settings.css';

const CURRENCIES = ['INR', 'USD', 'EUR', 'GBP', 'AED', 'SGD'];
const TABS = [
  { id: 'profile', label: 'Profile', icon: User },
  { id: 'preferences', label: 'Preferences', icon: Globe },
  { id: 'security', label: 'Security', icon: Shield },
  { id: 'account', label: 'Data & Plan', icon: Database },
];

export default function Settings() {
  const { user, logout, theme, toggleTheme } = useStore();
  const navigate = useNavigate();
  const updateProfile = useUpdateProfile();
  const isDark = theme === 'dark';

  const [activeTab, setActiveTab] = useState('profile');
  const [form, setForm] = useState({
    name: '',
    username: '',
    dateOfBirth: '',
    monthlyIncome: '',
    currency: 'INR',
    financialGoal: '',
    profileImage: '',
    avatar: 'zen_saver',
  });

  const [usernameStatus, setUsernameStatus] = useState(null);
  const [showAvatarPicker, setShowAvatarPicker] = useState(false);
  const [showUpgradeModal, setShowUpgradeModal] = useState(false);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [deleteConfirm, setDeleteConfirm] = useState('');

  // Granular loading states for every button
  const [exportingCsv, setExportingCsv] = useState(false);
  const [exportingJson, setExportingJson] = useState(false);
  const [sendingReset, setSendingReset] = useState(false);
  const [sendingVerify, setSendingVerify] = useState(false);
  const [loggingOut, setLoggingOut] = useState(false);
  const [deletingAccount, setDeletingAccount] = useState(false);
  const [uploadingPhoto, setUploadingPhoto] = useState(false);

  useEffect(() => {
    if (user) {
      setForm({
        name: user.name || '',
        username: user.username || '',
        dateOfBirth: user.dateOfBirth ? user.dateOfBirth.split('T')[0] : '',
        monthlyIncome: user.monthlyIncome || '',
        currency: user.currency || 'INR',
        financialGoal: user.financialGoal || '',
        profileImage: user.profileImage || '',
        avatar: user.avatar || 'zen_saver',
      });
    }
  }, [user]);

  // Debounced username availability check
  useEffect(() => {
    const clean = (form.username || '').replace(/^@/, '').toLowerCase().trim();
    const original = (user?.username || '').replace(/^@/, '').toLowerCase().trim();
    if (!clean) {
      setUsernameStatus(null);
      return;
    }
    if (clean === original) {
      setUsernameStatus('available');
      return;
    }
    if (clean.length < 3) {
      setUsernameStatus('invalid');
      return;
    }
    setUsernameStatus('checking');
    const timer = setTimeout(async () => {
      try {
        const res = await authApi.checkUsername(clean);
        setUsernameStatus(res.data?.available ? 'available' : 'taken');
      } catch {
        setUsernameStatus('taken');
      }
    }, 400);
    return () => clearTimeout(timer);
  }, [form.username, user?.username]);

  const fld = (e) => setForm((p) => ({ ...p, [e.target.name]: e.target.value }));

  const handleFileUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.size > 2 * 1024 * 1024) {
      toast.error('Image too large (max 2 MB)');
      return;
    }
    setUploadingPhoto(true);
    const reader = new FileReader();
    reader.onloadend = () => {
      const base64 = reader.result;
      setForm((p) => ({ ...p, profileImage: base64 }));
      updateProfile.mutate(
        { profileImage: base64 },
        {
          onSettled: () => setUploadingPhoto(false),
        }
      );
    };
    reader.readAsDataURL(file);
  };

  const submit = (e) => {
    e.preventDefault();
    if (usernameStatus === 'taken' || usernameStatus === 'invalid') {
      toast.error('Please pick a valid, available username.');
      return;
    }
    const cleanUsername = form.username ? form.username.replace(/^@/, '').toLowerCase().trim() : null;
    updateProfile.mutate({
      name: form.name.trim(),
      username: cleanUsername,
      dateOfBirth: form.dateOfBirth || null,
      monthlyIncome: Number(form.monthlyIncome) || 0,
      currency: form.currency,
      financialGoal: form.financialGoal.trim(),
      profileImage: form.profileImage,
      avatar: form.avatar,
    });
  };

  const handlePasswordReset = async () => {
    if (!user?.email) return toast.error('No email address linked to this account.');
    setSendingReset(true);
    try {
      await authApi.forgotPassword(user.email);
      toast.success('Password reset link sent to your email.');
    } catch {
      toast.error('Failed to send reset link.');
    } finally {
      setSendingReset(false);
    }
  };

  const handleResendVerification = async () => {
    if (!user?.email) return toast.error('No email address linked to this account.');
    setSendingVerify(true);
    try {
      await authApi.resendVerification(user.email);
      toast.success('Verification email sent.');
    } catch {
      toast.error('Failed to send verification email.');
    } finally {
      setSendingVerify(false);
    }
  };

  const handleLogout = async () => {
    setLoggingOut(true);
    try {
      await authApi.logout();
    } catch {
      /* proceed with local sign-out */
    }
    logout();
    navigate('/login');
  };

  const handleExportData = useCallback(async () => {
    setExportingCsv(true);
    try {
      const envelope = await transactionsApi.exportAll({});
      const transactions = envelope?.data?.transactions ?? [];
      if (transactions.length === 0) {
        toast.error('No transactions to export.');
        return;
      }
      const headers = ['Date', 'Type', 'Category', 'Amount', 'Merchant', 'Description', 'Source'];
      const rows = transactions.map((t) => [
        new Date(t.date).toLocaleDateString('en-IN'),
        t.type,
        t.category,
        t.amount,
        t.merchant || '',
        (t.description || '').replace(/,/g, ';'),
        t.source || 'manual',
      ]);
      const csv = [headers.join(','), ...rows.map((r) => r.join(','))].join('\n');
      const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `budgi-transactions-${new Date().toISOString().split('T')[0]}.csv`;
      link.click();
      URL.revokeObjectURL(url);
      toast.success(`Exported ${transactions.length} transactions.`);
    } catch (err) {
      toast.error(err.userMessage || 'Export failed.');
    } finally {
      setExportingCsv(false);
    }
  }, []);

  const handleExportJSON = useCallback(async () => {
    setExportingJson(true);
    try {
      const envelope = await transactionsApi.exportAll({});
      const transactions = envelope?.data?.transactions ?? [];
      const blob = new Blob([JSON.stringify(transactions, null, 2)], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `budgi-data-${new Date().toISOString().split('T')[0]}.json`;
      link.click();
      URL.revokeObjectURL(url);
      toast.success(`Exported ${transactions.length} transactions as JSON.`);
    } catch (err) {
      toast.error(err.userMessage || 'Export failed.');
    } finally {
      setExportingJson(false);
    }
  }, []);

  const handleDeleteAccount = async () => {
    if (deleteConfirm !== 'DELETE') return;
    setDeletingAccount(true);
    try {
      await authApi.deleteAccount();
      logout();
      navigate('/login');
      toast.success('Your account has been permanently deleted.');
    } catch {
      toast.error('Failed to delete account. Please try again.');
    } finally {
      setDeletingAccount(false);
    }
  };

  const initials = user?.name
    ? user.name
        .split(' ')
        .map((w) => w[0])
        .join('')
        .slice(0, 2)
        .toUpperCase()
    : '?';

  const memberCode = (user?._id || user?.id || '001052').toString().slice(-6).toUpperCase();
  const planLabel = user?.plan === 'pro' ? 'Pro' : user?.plan === 'elite' ? 'Elite' : 'Free';

  return (
    <div className="pf-page">
      <div className="pf-container">
        {/* ── Physical Brushed Profile Identity Card ── */}
        <motion.section
          className="pf-identity-card"
          initial={{ opacity: 0, y: 14 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.36, ease: [0.22, 1, 0.36, 1] }}
        >
          <span className="pf-card-grain" aria-hidden="true" />
          <div className="pf-identity-main">
            <div className="pf-avatar-wrap">
              {form.profileImage || user?.profileImage ? (
                <img
                  src={form.profileImage || user?.profileImage}
                  alt={user?.name || 'Profile'}
                  className="pf-avatar-img"
                  onClick={() => setShowAvatarPicker(true)}
                />
              ) : (
                <button
                  type="button"
                  className="pf-avatar-fallback"
                  onClick={() => setShowAvatarPicker(true)}
                  aria-label="Choose avatar"
                >
                  {initials}
                </button>
              )}
              <button
                type="button"
                className={`pf-avatar-cam ${uploadingPhoto ? 'is-btn-loading' : ''}`}
                onClick={() => document.getElementById('avatar-upload')?.click()}
                disabled={uploadingPhoto}
                aria-label="Upload profile photo"
                title="Upload profile photo"
              >
                {uploadingPhoto ? <span className="ui-btn-spinner" /> : <Camera size={13} />}
              </button>
              <input type="file" id="avatar-upload" hidden accept="image/*" onChange={handleFileUpload} />
            </div>

            <div className="pf-id-meta">
              <div className="pf-name-row">
                <h1 className="pf-name">{user?.name || 'BudGi Member'}</h1>
                <span className={`pf-plan-chip pf-plan-${user?.plan || 'free'}`}>{planLabel}</span>
              </div>
              <p className="pf-handle">
                @{user?.username || 'member'} · ID {memberCode}
              </p>

              <div className="pf-status-pills">
                <span className="pf-chip">
                  <Flame size={12} style={{ color: 'var(--amber)' }} />
                  {user?.streak?.count || 1}d streak
                </span>
                <span className="pf-chip">
                  <Globe size={12} />
                  {user?.currency || 'INR'}
                </span>
                {user?.isEmailVerified ? (
                  <span className="pf-chip pf-chip-ok">
                    <CheckCircle2 size={12} />
                    Email verified
                  </span>
                ) : (
                  <span className="pf-chip">
                    <Mail size={12} />
                    Unverified email
                  </span>
                )}
              </div>
            </div>

            <div className="pf-id-actions">
              <button
                type="button"
                className="pf-btn-outline"
                onClick={() => setShowAvatarPicker(true)}
              >
                Change avatar
              </button>
              {user?.plan === 'free' && (
                <button
                  type="button"
                  className="pf-btn-solid"
                  onClick={() => setShowUpgradeModal(true)}
                >
                  <Crown size={14} />
                  <span>Upgrade</span>
                </button>
              )}
            </div>
          </div>
        </motion.section>

        {/* ── Clean Segmented Navigation Tabs ── */}
        <nav className="pf-tabs" aria-label="Profile sections">
          {TABS.map(({ id, label, icon: Icon }) => {
            const active = activeTab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => setActiveTab(id)}
                className={`pf-tab ${active ? 'active' : ''}`}
              >
                <Icon size={14} />
                <span>{label}</span>
                {active && (
                  <motion.span
                    layoutId="pfTabUnderline"
                    className="pf-tab-pill"
                    transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                  />
                )}
              </button>
            );
          })}
        </nav>

        {/* ── Tab Panels ── */}
        <AnimatePresence mode="wait">
          {activeTab === 'profile' && (
            <motion.form
              key="tab-profile"
              className="pf-panel"
              onSubmit={submit}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -6 }}
              transition={{ duration: 0.22 }}
            >
              <div className="pf-panel-head">
                <h2>Personal Details</h2>
                <p>Control how your name, handle, and contact details appear across your workspace.</p>
              </div>

              <div className="pf-grid-2">
                <div className="pf-field">
                  <label htmlFor="pf-name">Full name</label>
                  <input
                    id="pf-name"
                    className="pf-input"
                    type="text"
                    name="name"
                    value={form.name}
                    onChange={fld}
                    placeholder="Your name"
                  />
                </div>

                <div className="pf-field">
                  <div className="pf-label-row">
                    <label htmlFor="pf-username">Username</label>
                    {usernameStatus === 'checking' && <span className="pf-u-muted">Checking…</span>}
                    {usernameStatus === 'available' && <span className="pf-u-ok">Available</span>}
                    {usernameStatus === 'taken' && <span className="pf-u-err">Already taken</span>}
                    {usernameStatus === 'invalid' && <span className="pf-u-warn">Min 3 chars</span>}
                  </div>
                  <div className="pf-input-prefix-wrap">
                    <span className="pf-prefix">@</span>
                    <input
                      id="pf-username"
                      className="pf-input pf-input-prefixed"
                      type="text"
                      name="username"
                      value={form.username}
                      onChange={(e) =>
                        setForm((p) => ({
                          ...p,
                          username: e.target.value.replace(/^@/, '').replace(/\s/g, '').toLowerCase(),
                        }))
                      }
                      placeholder="username"
                    />
                  </div>
                </div>

                <div className="pf-field">
                  <label htmlFor="pf-dob">Date of birth</label>
                  <input
                    id="pf-dob"
                    className="pf-input"
                    type="date"
                    name="dateOfBirth"
                    value={form.dateOfBirth}
                    onChange={fld}
                  />
                </div>

                <div className="pf-field">
                  <label htmlFor="pf-email">Email address</label>
                  <input
                    id="pf-email"
                    className="pf-input"
                    type="email"
                    value={user?.email || 'Not linked'}
                    disabled
                  />
                </div>
              </div>

              <div className="pf-panel-foot">
                <span className="pf-foot-note">Changes apply immediately across web &amp; Android.</span>
                <button
                  type="submit"
                  className={`pf-btn-solid ${updateProfile.isPending ? 'is-btn-loading' : ''}`}
                  disabled={updateProfile.isPending}
                >
                  {updateProfile.isPending ? (
                    <>
                      <span className="ui-btn-spinner" />
                      <span>Saving…</span>
                    </>
                  ) : (
                    <>
                      <Check size={14} />
                      <span>Save Changes</span>
                    </>
                  )}
                </button>
              </div>
            </motion.form>
          )}

          {activeTab === 'preferences' && (
            <motion.form
              key="tab-preferences"
              className="pf-panel"
              onSubmit={submit}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -6 }}
              transition={{ duration: 0.22 }}
            >
              <div className="pf-panel-head">
                <h2>Financial Preferences</h2>
                <p>Configure your base currency, monthly income baseline, and theme appearance.</p>
              </div>

              <div className="pf-grid-2">
                <div className="pf-field">
                  <label htmlFor="pf-currency">Base currency</label>
                  <select
                    id="pf-currency"
                    name="currency"
                    value={form.currency}
                    onChange={fld}
                    className="pf-input pf-select"
                  >
                    {CURRENCIES.map((c) => (
                      <option key={c} value={c}>
                        {c}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="pf-field">
                  <label htmlFor="pf-income">Monthly income baseline</label>
                  <input
                    id="pf-income"
                    className="pf-input"
                    type="number"
                    name="monthlyIncome"
                    value={form.monthlyIncome}
                    onChange={fld}
                    placeholder="55000"
                    min="0"
                  />
                </div>

                <div className="pf-field pf-span-2">
                  <label htmlFor="pf-goal">Primary financial focus</label>
                  <div className="pf-input-prefix-wrap">
                    <Target size={14} className="pf-icon-lead" />
                    <input
                      id="pf-goal"
                      className="pf-input pf-input-prefixed"
                      type="text"
                      name="financialGoal"
                      value={form.financialGoal}
                      onChange={fld}
                      placeholder="e.g. Build a 6-month emergency reserve"
                    />
                  </div>
                  <span className="pf-helper">Used by BudGi Copilot to frame monthly budget insights.</span>
                </div>
              </div>

              <div className="pf-row-divider" />

              <div className="pf-setting-row">
                <div className="pf-setting-copy">
                  <strong>Appearance</strong>
                  <span>Switch between Obsidian dark and Alabaster light themes.</span>
                </div>
                <button
                  type="button"
                  className="pf-btn-outline"
                  onClick={toggleTheme}
                >
                  {isDark ? <Sun size={14} /> : <Moon size={14} />}
                  <span>{isDark ? 'Switch to Light' : 'Switch to Dark'}</span>
                </button>
              </div>

              <div className="pf-panel-foot">
                <span className="pf-foot-note">Currency formatting updates every ledger chart.</span>
                <button
                  type="submit"
                  className={`pf-btn-solid ${updateProfile.isPending ? 'is-btn-loading' : ''}`}
                  disabled={updateProfile.isPending}
                >
                  {updateProfile.isPending ? (
                    <>
                      <span className="ui-btn-spinner" />
                      <span>Saving…</span>
                    </>
                  ) : (
                    <>
                      <Check size={14} />
                      <span>Save Preferences</span>
                    </>
                  )}
                </button>
              </div>
            </motion.form>
          )}

          {activeTab === 'security' && (
            <motion.div
              key="tab-security"
              className="pf-panel"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -6 }}
              transition={{ duration: 0.22 }}
            >
              <div className="pf-panel-head">
                <h2>Security &amp; Verification</h2>
                <p>Manage sign-in credentials and verify ownership across email and phone channels.</p>
              </div>

              <div className="pf-rows-stack">
                <div className="pf-setting-row">
                  <div className="pf-setting-copy">
                    <strong>Password</strong>
                    <span>Receive a one-time reset link at {user?.email || 'your email'}.</span>
                  </div>
                  <button
                    type="button"
                    className={`pf-btn-outline ${sendingReset ? 'is-btn-loading' : ''}`}
                    disabled={sendingReset || !user?.email}
                    onClick={handlePasswordReset}
                  >
                    {sendingReset ? (
                      <>
                        <span className="ui-btn-spinner" />
                        <span>Sending…</span>
                      </>
                    ) : (
                      <span>Send reset link</span>
                    )}
                  </button>
                </div>

                <div className="pf-setting-row">
                  <div className="pf-setting-copy">
                    <strong>Email verification</strong>
                    <span>
                      {user?.isEmailVerified
                        ? `${user?.email} is verified.`
                        : 'Confirm your email address for recovery alerts.'}
                    </span>
                  </div>
                  {user?.isEmailVerified ? (
                    <span className="pf-chip pf-chip-ok">
                      <Check size={12} /> Verified
                    </span>
                  ) : (
                    <button
                      type="button"
                      className={`pf-btn-outline ${sendingVerify ? 'is-btn-loading' : ''}`}
                      disabled={sendingVerify || !user?.email}
                      onClick={handleResendVerification}
                    >
                      {sendingVerify ? (
                        <>
                          <span className="ui-btn-spinner" />
                          <span>Sending…</span>
                        </>
                      ) : (
                        <span>Verify now</span>
                      )}
                    </button>
                  )}
                </div>

                <div className="pf-setting-row">
                  <div className="pf-setting-copy">
                    <strong>Mobile OTP Anchor</strong>
                    <span>{user?.phone ? `Linked to ${user.phone}` : 'No phone number linked yet.'}</span>
                  </div>
                  <span className={`pf-chip ${user?.phone ? 'pf-chip-ok' : ''}`}>
                    <Smartphone size={12} />
                    {user?.phone ? 'Active' : 'Not linked'}
                  </span>
                </div>
              </div>
            </motion.div>
          )}

          {activeTab === 'account' && (
            <motion.div
              key="tab-account"
              className="pf-panel-stack"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -6 }}
              transition={{ duration: 0.22 }}
            >
              {/* Export */}
              <div className="pf-panel">
                <div className="pf-panel-head">
                  <h2>Data Portability</h2>
                  <p>Export every recorded transaction at any time. Zero lock-in.</p>
                </div>
                <div className="pf-export-actions">
                  <button
                    type="button"
                    className={`pf-btn-solid ${exportingCsv ? 'is-btn-loading' : ''}`}
                    onClick={handleExportData}
                    disabled={exportingCsv || exportingJson}
                  >
                    {exportingCsv ? (
                      <>
                        <span className="ui-btn-spinner" />
                        <span>Preparing CSV…</span>
                      </>
                    ) : (
                      <>
                        <Download size={14} />
                        <span>Export CSV</span>
                      </>
                    )}
                  </button>
                  <button
                    type="button"
                    className={`pf-btn-outline ${exportingJson ? 'is-btn-loading' : ''}`}
                    onClick={handleExportJSON}
                    disabled={exportingCsv || exportingJson}
                  >
                    {exportingJson ? (
                      <>
                        <span className="ui-btn-spinner" />
                        <span>Preparing JSON…</span>
                      </>
                    ) : (
                      <>
                        <Download size={14} />
                        <span>Export JSON</span>
                      </>
                    )}
                  </button>
                </div>
              </div>

              {/* Subscription */}
              <div className="pf-panel">
                <div className="pf-setting-row">
                  <div className="pf-setting-copy">
                    <strong>Current plan: {planLabel}</strong>
                    <span>
                      {user?.plan === 'free'
                        ? 'Upgrade to unlock unlimited transactions, forecasts, and shared spaces.'
                        : 'Full access to BudGi Copilot, OCR receipts, and export tooling.'}
                    </span>
                  </div>
                  {user?.plan === 'free' && (
                    <button
                      type="button"
                      className="pf-btn-solid"
                      onClick={() => setShowUpgradeModal(true)}
                    >
                      <Crown size={14} />
                      <span>View Pro</span>
                      <ArrowRight size={13} />
                    </button>
                  )}
                </div>
              </div>

              {/* Session & Danger Zone */}
              <div className="pf-panel pf-panel-danger">
                <div className="pf-setting-row">
                  <div className="pf-setting-copy">
                    <strong>Sign out</strong>
                    <span>End your current session on this browser.</span>
                  </div>
                  <button
                    type="button"
                    className={`pf-btn-outline ${loggingOut ? 'is-btn-loading' : ''}`}
                    disabled={loggingOut}
                    onClick={handleLogout}
                  >
                    {loggingOut ? (
                      <>
                        <span className="ui-btn-spinner" />
                        <span>Signing out…</span>
                      </>
                    ) : (
                      <>
                        <LogOut size={14} />
                        <span>Sign out</span>
                      </>
                    )}
                  </button>
                </div>

                <div className="pf-row-divider" />

                <div className="pf-setting-row">
                  <div className="pf-setting-copy">
                    <strong className="pf-danger-text">Delete account</strong>
                    <span>Permanently erase all transactions, budgets, goals, and profile records.</span>
                  </div>
                  <button
                    type="button"
                    className="pf-btn-danger"
                    onClick={() => {
                      setDeleteConfirm('');
                      setShowDeleteModal(true);
                    }}
                  >
                    <Trash2 size={14} />
                    <span>Delete account</span>
                  </button>
                </div>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </div>

      {/* Upgrade Modal */}
      {typeof document !== 'undefined' &&
        createPortal(
          <AnimatePresence>
            {showUpgradeModal && (
              <motion.div
                className="pf-modal-backdrop"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                onClick={() => setShowUpgradeModal(false)}
              >
                <motion.div
                  className="pf-modal"
                  initial={{ opacity: 0, scale: 0.95, y: 16 }}
                  animate={{ opacity: 1, scale: 1, y: 0 }}
                  exit={{ opacity: 0, scale: 0.95, y: 12 }}
                  transition={{ duration: 0.24, ease: [0.22, 1, 0.36, 1] }}
                  onClick={(e) => e.stopPropagation()}
                >
                  <button
                    type="button"
                    className="pf-modal-close"
                    onClick={() => setShowUpgradeModal(false)}
                    aria-label="Close"
                  >
                    <X size={16} />
                  </button>
                  <div className="pf-modal-icon">
                    <Crown size={22} />
                  </div>
                  <h3>BudGi Pro</h3>
                  <p className="pf-modal-sub">Automated tracking without transaction limits.</p>
                  <div className="pf-modal-features">
                    {[
                      'Unlimited transactions',
                      'Private BudGi Copilot',
                      'Runway & velocity forecasts',
                      'OCR receipt scanning',
                      'Smart budget alerts',
                      'Full CSV & JSON exports',
                    ].map((item) => (
                      <div key={item} className="pf-modal-feat">
                        <Check size={14} style={{ color: 'var(--green)' }} />
                        <span>{item}</span>
                      </div>
                    ))}
                  </div>
                  <div className="pf-modal-price">
                    <strong>₹299</strong>
                    <span>/ month</span>
                  </div>
                  <button
                    type="button"
                    className="pf-btn-solid pf-btn-block"
                    onClick={() => {
                      setShowUpgradeModal(false);
                      toast.success('Pro billing opens soon. Early access enabled.');
                    }}
                  >
                    <span>Notify me on launch</span>
                    <ArrowRight size={14} />
                  </button>
                  <span className="pf-modal-note">Cancel anytime · 7-day free trial</span>
                </motion.div>
              </motion.div>
            )}
          </AnimatePresence>,
          document.body
        )}

      {/* Delete Account Modal */}
      {typeof document !== 'undefined' &&
        createPortal(
          <AnimatePresence>
            {showDeleteModal && (
              <motion.div
                className="pf-modal-backdrop"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                onClick={() => !deletingAccount && setShowDeleteModal(false)}
              >
                <motion.div
                  className="pf-modal"
                  initial={{ opacity: 0, scale: 0.95, y: 16 }}
                  animate={{ opacity: 1, scale: 1, y: 0 }}
                  exit={{ opacity: 0, scale: 0.95, y: 12 }}
                  transition={{ duration: 0.24, ease: [0.22, 1, 0.36, 1] }}
                  onClick={(e) => e.stopPropagation()}
                >
                  <button
                    type="button"
                    className="pf-modal-close"
                    onClick={() => !deletingAccount && setShowDeleteModal(false)}
                    aria-label="Close"
                  >
                    <X size={16} />
                  </button>
                  <div className="pf-modal-icon pf-modal-icon-danger">
                    <AlertTriangle size={22} />
                  </div>
                  <h3>Delete account permanently</h3>
                  <p className="pf-modal-sub">
                    All transactions, budgets, goals, and settings will be wiped and cannot be recovered.
                  </p>
                  <div className="pf-field" style={{ textAlign: 'left', marginTop: 16 }}>
                    <label htmlFor="pf-del-confirm">Type DELETE to confirm</label>
                    <input
                      id="pf-del-confirm"
                      className="pf-input"
                      type="text"
                      value={deleteConfirm}
                      onChange={(e) => setDeleteConfirm(e.target.value)}
                      placeholder="DELETE"
                      autoComplete="off"
                    />
                  </div>
                  <div className="pf-modal-actions">
                    <button
                      type="button"
                      className="pf-btn-outline"
                      disabled={deletingAccount}
                      onClick={() => setShowDeleteModal(false)}
                    >
                      Cancel
                    </button>
                    <button
                      type="button"
                      className={`pf-btn-danger-solid ${deletingAccount ? 'is-btn-loading' : ''}`}
                      disabled={deleteConfirm !== 'DELETE' || deletingAccount}
                      onClick={handleDeleteAccount}
                    >
                      {deletingAccount ? (
                        <>
                          <span className="ui-btn-spinner" />
                          <span>Deleting…</span>
                        </>
                      ) : (
                        <>
                          <Trash2 size={14} />
                          <span>Delete forever</span>
                        </>
                      )}
                    </button>
                  </div>
                </motion.div>
              </motion.div>
            )}
          </AnimatePresence>,
          document.body
        )}

      {/* Avatar Picker Modal */}
      {typeof document !== 'undefined' &&
        createPortal(
          <AnimatePresence>
            {showAvatarPicker && (
              <motion.div
                className="pf-modal-backdrop"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                onClick={() => setShowAvatarPicker(false)}
              >
                <motion.div
                  className="pf-modal pf-modal-wide"
                  initial={{ opacity: 0, scale: 0.95, y: 16 }}
                  animate={{ opacity: 1, scale: 1, y: 0 }}
                  exit={{ opacity: 0, scale: 0.95, y: 12 }}
                  transition={{ duration: 0.24, ease: [0.22, 1, 0.36, 1] }}
                  onClick={(e) => e.stopPropagation()}
                >
                  <button
                    type="button"
                    className="pf-modal-close"
                    onClick={() => setShowAvatarPicker(false)}
                    aria-label="Close"
                  >
                    <X size={16} />
                  </button>
                  <h3>Profile avatar</h3>
                  <p className="pf-modal-sub">Upload a custom photo or select a preset illustration.</p>

                  <div className="pf-avatar-grid">
                    <button
                      type="button"
                      className="pf-avatar-opt pf-avatar-upload"
                      onClick={() => {
                        setShowAvatarPicker(false);
                        document.getElementById('avatar-upload')?.click();
                      }}
                    >
                      <Camera size={20} />
                      <span>Upload</span>
                    </button>
                    {BITMOJIS.map((url, i) => (
                      <button
                        key={url}
                        type="button"
                        className={`pf-avatar-opt ${form.profileImage === url ? 'selected' : ''}`}
                        onClick={() => {
                          setForm((p) => ({ ...p, profileImage: url }));
                          setShowAvatarPicker(false);
                          updateProfile.mutate({ profileImage: url });
                        }}
                      >
                        <img src={url} alt={`Preset avatar ${i + 1}`} />
                        {form.profileImage === url && (
                          <span className="pf-avatar-tick">
                            <Check size={10} />
                          </span>
                        )}
                      </button>
                    ))}
                  </div>

                  {form.profileImage && (
                    <button
                      type="button"
                      className="pf-btn-outline pf-btn-block"
                      style={{ marginTop: 16 }}
                      onClick={() => {
                        setForm((p) => ({ ...p, profileImage: '' }));
                        setShowAvatarPicker(false);
                        updateProfile.mutate({ profileImage: '' });
                      }}
                    >
                      Remove current photo
                    </button>
                  )}
                </motion.div>
              </motion.div>
            )}
          </AnimatePresence>,
          document.body
        )}
    </div>
  );
}
