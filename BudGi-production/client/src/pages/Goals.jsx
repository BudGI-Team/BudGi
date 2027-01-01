import { useState, useMemo } from 'react';
import { createPortal } from 'react-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Target,
  Plus,
  Trash2,
  TrendingUp,
  Calendar,
  CheckCircle,
  X,
  Coins,
  Home,
  Car,
  Plane,
  Heart,
  GraduationCap,
  Smartphone,
  DollarSign,
  Building,
  HeartPulse,
  Shield,
  Gift,
  Timer,
  Trophy,
  AlertTriangle,
  ArrowRight,
  Gauge,
} from '../lib/icons';
import { goalsApi } from '../lib/api';
import { useAnalytics } from '../hooks/useAI';
import useStore from '../store/useStore';
import toast from 'react-hot-toast';
import Confetti from '../components/ui/Confetti';
import ConfirmModal from '../components/ui/ConfirmModal';
import ConcentricGoalsChart from '../components/charts/ConcentricGoalsChart';
import { fmt } from '../lib/utils';
import './Goals.css';

// Clean icon map with unicode escape keys for backward compatibility with legacy records
const ICON_MAP = {
  Target,
  Home,
  Car,
  Plane,
  Heart,
  GraduationCap,
  Smartphone,
  DollarSign,
  Building,
  HeartPulse,
  Shield,
  Gift,
  '\u{1F3AF}': Target,
  '\u{1F3E0}': Home,
  '\u{1F697}': Car,
  '\u{2708}\u{FE0F}': Plane,
  '\u{1F48D}': Heart,
  '\u{1F393}': GraduationCap,
  '\u{1F4F1}': Smartphone,
  '\u{1F4B0}': DollarSign,
  '\u{1F3E6}': Building,
  '\u{1FA7A}': HeartPulse,
  '\u{1F6E1}\u{FE0F}': Shield,
  '\u{1F389}': Gift,
};

const ICONS = [
  'Target',
  'Home',
  'Car',
  'Plane',
  'Heart',
  'GraduationCap',
  'Smartphone',
  'DollarSign',
  'Building',
  'HeartPulse',
  'Shield',
  'Gift',
];

const QUICK_AMOUNTS = [500, 1000, 5000];

const GOAL_FILTERS = [
  { id: 'active', label: 'Active' },
  { id: 'completed', label: 'Completed' },
  { id: 'all', label: 'All' },
];

export default function Goals() {
  const { user } = useStore();
  const currency = user?.currency || 'INR';
  const qc = useQueryClient();

  const [filter, setFilter] = useState('active');
  const [deleteId, setDeleteId] = useState(null);
  const [showCreate, setShowCreate] = useState(false);
  const [addingTo, setAddingTo] = useState(null); // { id, title, remaining, suggested }
  const [addAmt, setAddAmt] = useState('');
  const [quickLoadingKey, setQuickLoadingKey] = useState(null);
  const [showConfetti, setShowConfetti] = useState(false);

  const [form, setForm] = useState({
    title: '',
    targetAmount: '',
    deadline: '',
    category: 'savings',
    icon: 'Target',
    color: '#1DBF81',
  });

  const { data: analytics } = useAnalytics();
  const { data, isLoading } = useQuery({
    queryKey: ['goals'],
    queryFn: () => goalsApi.list(),
  });

  const rawGoals = useMemo(() => data?.data?.goals || [], [data]);
  const monthlySavings = analytics?.savingsRate?.savings || 0;

  const createMut = useMutation({
    mutationFn: (payload) => goalsApi.create(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['goals'] });
      setShowCreate(false);
      setForm({
        title: '',
        targetAmount: '',
        deadline: '',
        category: 'savings',
        icon: 'Target',
        color: '#1DBF81',
      });
      toast.success('Goal created.');
    },
    onError: (err) => {
      toast.error(err.userMessage || 'Failed to create goal.');
    },
  });

  const addMut = useMutation({
    mutationFn: ({ id, amount }) => goalsApi.addSavings(id, amount),
    onSuccess: (res) => {
      qc.invalidateQueries({ queryKey: ['goals'] });
      const goal = res?.data?.goal;
      setAddingTo(null);
      setAddAmt('');
      setQuickLoadingKey(null);
      if (goal?.isCompleted) {
        setShowConfetti(true);
        toast.success('Goal completed.');
      } else {
        toast.success('Contribution logged.');
      }
    },
    onError: (err) => {
      setQuickLoadingKey(null);
      toast.error(err.userMessage || 'Failed to log contribution.');
    },
  });

  const deleteMut = useMutation({
    mutationFn: (id) => goalsApi.remove(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['goals'] });
      setDeleteId(null);
      toast.success('Goal deleted.');
    },
    onError: () => {
      toast.error('Failed to delete goal.');
    },
  });

  const enrichedGoals = useMemo(() => {
    const today = new Date();
    return rawGoals.map((goal) => {
      const remaining = Math.max(0, (goal.targetAmount || 0) - (goal.currentAmount || 0));
      const progressPct =
        goal.targetAmount > 0 ? Math.min(100, Math.round((goal.currentAmount / goal.targetAmount) * 100)) : 0;

      let monthsLeft = null;
      let requiredMonthly = null;
      let status = 'flexible';

      if (goal.isCompleted || remaining === 0) {
        status = 'achieved';
      } else if (goal.deadline) {
        const deadlineDate = new Date(goal.deadline);
        monthsLeft = Math.max(0.25, (deadlineDate - today) / (1000 * 60 * 60 * 24 * 30.4));
        requiredMonthly = remaining / monthsLeft;

        if (monthlySavings > 0 && requiredMonthly > monthlySavings * 0.8) status = 'at_risk';
        else if (monthlySavings > 0 && requiredMonthly > monthlySavings * 0.45) status = 'needs_attention';
        else status = 'on_track';
      }

      return {
        ...goal,
        remaining,
        monthsLeft,
        requiredMonthly,
        requiredWeekly: requiredMonthly ? requiredMonthly / 4.33 : null,
        status,
        progressPct,
      };
    });
  }, [rawGoals, monthlySavings]);

  const activeGoals = useMemo(() => {
    const weight = { at_risk: 4, needs_attention: 3, on_track: 2, flexible: 1, achieved: 0 };
    return enrichedGoals
      .filter((g) => !g.isCompleted)
      .sort((a, b) => (weight[b.status] - weight[a.status]) || (b.progressPct - a.progressPct));
  }, [enrichedGoals]);

  const completedGoals = useMemo(
    () => enrichedGoals.filter((g) => g.isCompleted),
    [enrichedGoals]
  );

  const visibleGoals =
    filter === 'active' ? activeGoals : filter === 'completed' ? completedGoals : enrichedGoals;

  const totalSaved = enrichedGoals.reduce((s, g) => s + (g.currentAmount || 0), 0);
  const totalTarget = enrichedGoals.reduce((s, g) => s + (g.targetAmount || 0), 0);
  const remainingTotal = Math.max(0, totalTarget - totalSaved);
  const fundedPct = totalTarget > 0 ? Math.min(100, Math.round((totalSaved / totalTarget) * 100)) : 0;
  const totalRequiredMonthly = activeGoals.reduce((s, g) => s + (g.requiredMonthly || 0), 0);
  const overallMonths = monthlySavings > 0 ? Math.ceil(remainingTotal / monthlySavings) : null;

  const handleCreate = (e) => {
    e.preventDefault();
    if (!form.title.trim() || !form.targetAmount) {
      toast.error('Enter a goal name and target amount.');
      return;
    }
    createMut.mutate({
      ...form,
      title: form.title.trim(),
      targetAmount: Number(form.targetAmount),
      deadline: form.deadline || null,
    });
  };

  const handleAddSubmit = (e) => {
    e.preventDefault();
    const num = Number(addAmt);
    if (!num || num <= 0) {
      toast.error('Enter a valid amount.');
      return;
    }
    addMut.mutate({ id: addingTo.id, amount: num });
  };

  const handleQuickDeposit = (goal, amount) => {
    setQuickLoadingKey(`${goal._id}-${amount}`);
    addMut.mutate({ id: goal._id, amount });
  };

  return (
    <div className="gl-page">
      <Confetti active={showConfetti} />

      {/* Header */}
      <header className="gl-header">
        <div>
          <h1 className="gl-title">Goals</h1>
          <p className="gl-sub">Ring-fence savings with clear deadlines and practical monthly pace guidance.</p>
        </div>
        <button type="button" className="gl-btn-solid" onClick={() => setShowCreate(true)}>
          <Plus size={16} />
          <span>New goal</span>
        </button>
      </header>

      {/* Portfolio Overview */}
      {enrichedGoals.length > 0 && (
        <section className="gl-overview-grid">
          <div className="gl-summary-card">
            <div className="gl-summary-top">
              <div className="gl-summary-label-row">
                <Gauge size={14} />
                <span>PORTFOLIO PACE</span>
              </div>
              <span
                className={`gl-pill ${
                  totalRequiredMonthly > monthlySavings && monthlySavings > 0
                    ? 'warn'
                    : totalRequiredMonthly > 0
                      ? 'ok'
                      : ''
                }`}
              >
                {totalRequiredMonthly > monthlySavings && monthlySavings > 0
                  ? 'Behind pace'
                  : totalRequiredMonthly > 0
                    ? 'On track'
                    : 'Flexible'}
              </span>
            </div>

            <div className="gl-summary-hero">
              <strong>{fmt(totalSaved, currency)}</strong>
              <span>saved of {fmt(totalTarget, currency)}</span>
            </div>

            <div className="gl-bar-wrap">
              <div className="gl-bar-track">
                <motion.div
                  className="gl-bar-fill"
                  initial={{ width: 0 }}
                  animate={{ width: `${fundedPct}%` }}
                  transition={{ duration: 0.6, ease: [0.22, 1, 0.36, 1] }}
                />
              </div>
              <div className="gl-bar-meta">
                <span>{fundedPct}% funded</span>
                <span>{fmt(remainingTotal, currency)} left</span>
              </div>
            </div>

            <div className="gl-stat-strip">
              <div className="gl-stat-item">
                <span>MONTHLY SAVED</span>
                <strong>{fmt(monthlySavings, currency)}</strong>
              </div>
              <div className="gl-stat-item">
                <span>NEEDED / MO</span>
                <strong>{totalRequiredMonthly > 0 ? fmt(totalRequiredMonthly, currency) : 'Open'}</strong>
              </div>
              <div className="gl-stat-item">
                <span>EST. FINISH</span>
                <strong>{overallMonths ? `${overallMonths} mo` : 'Flexible'}</strong>
              </div>
              <div className="gl-stat-item">
                <span>GOALS</span>
                <strong>
                  {activeGoals.length} active · {completedGoals.length} done
                </strong>
              </div>
            </div>

            {totalRequiredMonthly > monthlySavings && monthlySavings > 0 ? (
              <div className="gl-note warn">
                <AlertTriangle size={15} />
                <span>
                  Short by {fmt(totalRequiredMonthly - monthlySavings, currency)}/mo to meet every deadline on time.
                </span>
              </div>
            ) : totalRequiredMonthly > 0 ? (
              <div className="gl-note ok">
                <CheckCircle size={15} />
                <span>Your current monthly savings rate covers every active milestone target.</span>
              </div>
            ) : (
              <div className="gl-note">
                <Target size={15} />
                <span>Add a target date to any goal to calculate suggested monthly and weekly deposits.</span>
              </div>
            )}
          </div>

          <ConcentricGoalsChart
            goals={enrichedGoals}
            totalSaved={totalSaved}
            totalTarget={totalTarget}
            currency={currency}
            onNewGoal={() => setShowCreate(true)}
            onSelectGoal={(goal) => {
              const el = document.getElementById(`goal-${goal._id}`);
              if (el) el.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }}
          />
        </section>
      )}

      {/* Filter Bar */}
      {enrichedGoals.length > 0 && (
        <div className="gl-toolbar">
          <div className="gl-tabs" role="tablist">
            {GOAL_FILTERS.map((tab) => {
              const active = filter === tab.id;
              const count =
                tab.id === 'active'
                  ? activeGoals.length
                  : tab.id === 'completed'
                    ? completedGoals.length
                    : enrichedGoals.length;
              return (
                <button
                  key={tab.id}
                  type="button"
                  role="tab"
                  aria-selected={active}
                  onClick={() => setFilter(tab.id)}
                  className={`gl-tab ${active ? 'active' : ''}`}
                >
                  <span>{tab.label}</span>
                  <small>{count}</small>
                </button>
              );
            })}
          </div>
        </div>
      )}

      {/* Goals Grid / Empty / Loading */}
      {isLoading ? (
        <div className="gl-grid">
          {[1, 2, 3].map((n) => (
            <div key={n} className="gl-card shimmer" style={{ height: 248 }} />
          ))}
        </div>
      ) : rawGoals.length === 0 ? (
        <motion.div
          className="gl-empty"
          initial={{ opacity: 0, y: 12 }}
          animate={{ opacity: 1, y: 0 }}
        >
          <div className="gl-empty-icon">
            <Target size={26} />
          </div>
          <h2>Create your first goal</h2>
          <p>
            Set a clear target — emergency reserve, laptop, or travel — and track every contribution without mixing it
            into daily spending.
          </p>
          <button type="button" className="gl-btn-solid" onClick={() => setShowCreate(true)}>
            <Plus size={15} />
            <span>Create goal</span>
          </button>
        </motion.div>
      ) : visibleGoals.length === 0 ? (
        <div className="gl-empty gl-empty-compact">
          <Trophy size={22} style={{ color: 'var(--text-muted)' }} />
          <p>
            {filter === 'active'
              ? 'All current goals are completed. Ready to add your next milestone?'
              : 'No completed goals yet — keep contributing consistently.'}
          </p>
          {filter === 'active' && (
            <button type="button" className="gl-btn-outline" onClick={() => setShowCreate(true)}>
              <Plus size={14} /> New goal
            </button>
          )}
        </div>
      ) : (
        <div className="gl-grid">
          <AnimatePresence>
            {visibleGoals.map((goal, idx) => {
              const IconCmp = ICON_MAP[goal.icon] || Target;
              const statusMeta = {
                achieved: { label: 'Completed', cls: 'ok' },
                on_track: { label: 'On track', cls: 'ok' },
                needs_attention: { label: 'Needs focus', cls: 'warn' },
                at_risk: { label: 'At risk', cls: 'err' },
                flexible: { label: 'Flexible', cls: '' },
              }[goal.status] || { label: 'Flexible', cls: '' };

              return (
                <motion.article
                  key={goal._id}
                  id={`goal-${goal._id}`}
                  className={`gl-card ${goal.isCompleted ? 'is-done' : ''}`}
                  initial={{ opacity: 0, y: 12 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, scale: 0.96 }}
                  transition={{ delay: idx * 0.04, duration: 0.28 }}
                >
                  <div className="gl-card-head">
                    <div className="gl-icon-tile">
                      <IconCmp size={18} />
                    </div>
                    <div className="gl-card-badges">
                      <span className={`gl-pill ${statusMeta.cls}`}>{statusMeta.label}</span>
                      <button
                        type="button"
                        className="gl-icon-del"
                        onClick={() => setDeleteId(goal._id)}
                        aria-label={`Delete ${goal.title}`}
                        title="Delete goal"
                      >
                        <Trash2 size={14} />
                      </button>
                    </div>
                  </div>

                  <div className="gl-card-body">
                    <h3>{goal.title}</h3>
                    <div className="gl-amounts">
                      <strong>{fmt(goal.currentAmount, currency)}</strong>
                      <span>of {fmt(goal.targetAmount, currency)}</span>
                    </div>

                    <div className="gl-bar-track">
                      <motion.div
                        className={`gl-bar-fill ${goal.isCompleted ? 'ok' : ''}`}
                        initial={{ width: 0 }}
                        animate={{ width: `${goal.progressPct}%` }}
                        transition={{ duration: 0.55, ease: [0.22, 1, 0.36, 1] }}
                      />
                    </div>

                    <div className="gl-meta-row">
                      <span>{goal.progressPct}% complete</span>
                      <span>
                        {goal.isCompleted ? (
                          'Target met'
                        ) : goal.requiredMonthly ? (
                          <>
                            <Timer size={12} /> {fmt(goal.requiredMonthly, currency)}/mo needed
                          </>
                        ) : (
                          `${fmt(goal.remaining, currency)} left`
                        )}
                      </span>
                    </div>

                    {!goal.isCompleted && goal.requiredWeekly > 0 && (
                      <div className="gl-pace-hint">
                        <TrendingUp size={12} />
                        <span>
                          About {fmt(Math.ceil(goal.requiredWeekly), currency)}/week ·{' '}
                          {goal.monthsLeft ? `${Math.ceil(goal.monthsLeft)} mo left` : 'Flexible timeline'}
                        </span>
                      </div>
                    )}
                  </div>

                  {!goal.isCompleted && (
                    <div className="gl-card-foot">
                      <div className="gl-quick-chips">
                        {QUICK_AMOUNTS.map((amt) => {
                          const key = `${goal._id}-${amt}`;
                          const isBusy = quickLoadingKey === key && addMut.isPending;
                          return (
                            <button
                              key={amt}
                              type="button"
                              className={`gl-chip-btn ${isBusy ? 'is-btn-loading' : ''}`}
                              disabled={addMut.isPending}
                              onClick={() => handleQuickDeposit(goal, amt)}
                            >
                              {isBusy ? <span className="ui-btn-spinner" /> : `+${fmt(amt, currency)}`}
                            </button>
                          );
                        })}
                      </div>
                      <button
                        type="button"
                        className="gl-add-custom"
                        disabled={addMut.isPending}
                        onClick={() => {
                          setAddAmt(goal.requiredMonthly ? String(Math.round(goal.requiredMonthly)) : '');
                          setAddingTo({
                            id: goal._id,
                            title: goal.title,
                            remaining: goal.remaining,
                            suggested: goal.requiredMonthly,
                          });
                        }}
                      >
                        <Plus size={14} />
                        <span>Custom</span>
                      </button>
                    </div>
                  )}
                </motion.article>
              );
            })}
          </AnimatePresence>
        </div>
      )}

      {/* Create Goal Modal */}
      {typeof document !== 'undefined' &&
        createPortal(
          <AnimatePresence>
            {showCreate && (
              <motion.div
                className="gl-modal-backdrop"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                onClick={() => !createMut.isPending && setShowCreate(false)}
              >
                <motion.div
                  className="gl-modal"
                  initial={{ opacity: 0, scale: 0.95, y: 16 }}
                  animate={{ opacity: 1, scale: 1, y: 0 }}
                  exit={{ opacity: 0, scale: 0.95, y: 12 }}
                  transition={{ duration: 0.24, ease: [0.22, 1, 0.36, 1] }}
                  onClick={(e) => e.stopPropagation()}
                >
                  <div className="gl-modal-head">
                    <div>
                      <h2>Create goal</h2>
                      <p>Define your target and optional deadline for automated pacing.</p>
                    </div>
                    <button
                      type="button"
                      className="gl-icon-del"
                      onClick={() => !createMut.isPending && setShowCreate(false)}
                      aria-label="Close"
                    >
                      <X size={16} />
                    </button>
                  </div>

                  <form className="gl-form" onSubmit={handleCreate}>
                    <div className="gl-field">
                      <label htmlFor="gl-title">Goal name</label>
                      <input
                        id="gl-title"
                        className="gl-input"
                        type="text"
                        placeholder="Emergency Fund, Laptop, Japan Trip…"
                        value={form.title}
                        onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))}
                        required
                        autoFocus
                      />
                    </div>

                    <div className="gl-form-row">
                      <div className="gl-field">
                        <label htmlFor="gl-target">Target ({currency})</label>
                        <div className="gl-input-wrap">
                          <DollarSign size={14} className="gl-input-ico" />
                          <input
                            id="gl-target"
                            className="gl-input pl"
                            type="number"
                            min="1"
                            placeholder="50000"
                            value={form.targetAmount}
                            onChange={(e) => setForm((p) => ({ ...p, targetAmount: e.target.value }))}
                            required
                          />
                        </div>
                      </div>

                      <div className="gl-field">
                        <label htmlFor="gl-deadline">Target date (optional)</label>
                        <div className="gl-input-wrap">
                          <Calendar size={14} className="gl-input-ico" />
                          <input
                            id="gl-deadline"
                            className="gl-input pl"
                            type="date"
                            value={form.deadline}
                            onChange={(e) => setForm((p) => ({ ...p, deadline: e.target.value }))}
                          />
                        </div>
                      </div>
                    </div>

                    <div className="gl-field">
                      <label>Icon</label>
                      <div className="gl-icon-grid">
                        {ICONS.map((ic) => {
                          const IconCmp = ICON_MAP[ic];
                          return (
                            <button
                              key={ic}
                              type="button"
                              className={`gl-icon-opt ${form.icon === ic ? 'active' : ''}`}
                              onClick={() => setForm((p) => ({ ...p, icon: ic }))}
                              aria-label={ic}
                            >
                              <IconCmp size={16} />
                            </button>
                          );
                        })}
                      </div>
                    </div>

                    <button
                      type="submit"
                      className={`gl-btn-solid gl-btn-block ${createMut.isPending ? 'is-btn-loading' : ''}`}
                      disabled={createMut.isPending}
                    >
                      {createMut.isPending ? (
                        <>
                          <span className="ui-btn-spinner" />
                          <span>Creating goal…</span>
                        </>
                      ) : (
                        <>
                          <Plus size={15} />
                          <span>Create goal</span>
                        </>
                      )}
                    </button>
                  </form>
                </motion.div>
              </motion.div>
            )}
          </AnimatePresence>,
          document.body
        )}

      {/* Custom Deposit Modal */}
      {typeof document !== 'undefined' &&
        createPortal(
          <AnimatePresence>
            {addingTo && (
              <motion.div
                className="gl-modal-backdrop"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                onClick={() => !addMut.isPending && setAddingTo(null)}
              >
                <motion.div
                  className="gl-modal gl-modal-sm"
                  initial={{ opacity: 0, scale: 0.95, y: 16 }}
                  animate={{ opacity: 1, scale: 1, y: 0 }}
                  exit={{ opacity: 0, scale: 0.95, y: 12 }}
                  transition={{ duration: 0.24, ease: [0.22, 1, 0.36, 1] }}
                  onClick={(e) => e.stopPropagation()}
                >
                  <div className="gl-modal-head">
                    <div>
                      <h2>Add funds</h2>
                      <p>{addingTo.title} · {fmt(addingTo.remaining, currency)} remaining</p>
                    </div>
                    <button
                      type="button"
                      className="gl-icon-del"
                      onClick={() => !addMut.isPending && setAddingTo(null)}
                      aria-label="Close"
                    >
                      <X size={16} />
                    </button>
                  </div>

                  <form className="gl-form" onSubmit={handleAddSubmit}>
                    <div className="gl-field">
                      <label htmlFor="gl-deposit">Amount ({currency})</label>
                      <div className="gl-input-wrap">
                        <Coins size={14} className="gl-input-ico" />
                        <input
                          id="gl-deposit"
                          className="gl-input pl"
                          type="number"
                          min="1"
                          placeholder="5000"
                          value={addAmt}
                          onChange={(e) => setAddAmt(e.target.value)}
                          required
                          autoFocus
                        />
                      </div>
                    </div>

                    {addingTo.suggested > 0 && (
                      <button
                        type="button"
                        className="gl-suggest-btn"
                        onClick={() => setAddAmt(String(Math.round(addingTo.suggested)))}
                      >
                        <span>Use monthly target: <strong>{fmt(addingTo.suggested, currency)}</strong></span>
                        <ArrowRight size={13} />
                      </button>
                    )}

                    <button
                      type="submit"
                      className={`gl-btn-solid gl-btn-block ${addMut.isPending ? 'is-btn-loading' : ''}`}
                      disabled={addMut.isPending}
                    >
                      {addMut.isPending ? (
                        <>
                          <span className="ui-btn-spinner" />
                          <span>Adding funds…</span>
                        </>
                      ) : (
                        <span>Log contribution</span>
                      )}
                    </button>
                  </form>
                </motion.div>
              </motion.div>
            )}
          </AnimatePresence>,
          document.body
        )}

      <ConfirmModal
        open={!!deleteId}
        onClose={() => !deleteMut.isPending && setDeleteId(null)}
        onConfirm={() => {
          if (deleteId) deleteMut.mutate(deleteId);
        }}
        title="Delete Goal"
        message="Are you sure you want to delete this goal? This cannot be undone."
        confirmText="Delete goal"
        loading={deleteMut.isPending}
        variant="danger"
      />
    </div>
  );
}
