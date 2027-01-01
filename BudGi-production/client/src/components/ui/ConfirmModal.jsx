import React from 'react';
import Modal from './Modal';
import { motion } from 'framer-motion';
import { AlertTriangle, ShieldCheck } from '../../lib/icons';
import Icon3D from './Icon3D';

export default function ConfirmModal({
  open,
  onClose,
  onConfirm,
  title,
  message,
  confirmText = 'Delete',
  cancelText = 'Cancel',
  isDanger = true,
  variant,
  loading = false,
}) {
  const dangerMode = variant ? variant === 'danger' : isDanger;

  return (
    <Modal open={open} onClose={onClose} title={title} maxWidth={440}>
      <div className="confirm-modal-body">
        <div className="confirm-modal-lead">
          <Icon3D
            icon={dangerMode ? AlertTriangle : ShieldCheck}
            variant={dangerMode ? 'coral' : 'cyan'}
            size="lg"
          />
          <p className="confirm-modal-msg">{message}</p>
        </div>

        <div className="confirm-modal-actions">
          <motion.button
            type="button"
            className="btn btn-secondary"
            whileTap={{ scale: 0.96 }}
            disabled={loading}
            onClick={onClose}
          >
            {cancelText}
          </motion.button>
          <motion.button
            type="button"
            className={`btn ${dangerMode ? 'btn-danger-solid' : 'btn-primary'} ${loading ? 'is-btn-loading' : ''}`}
            whileTap={{ scale: 0.96 }}
            disabled={loading}
            onClick={() => {
              onConfirm();
              if (!loading && !variant) onClose();
            }}
          >
            {loading ? (
              <>
                <span className="ui-btn-spinner" />
                <span>Processing…</span>
              </>
            ) : (
              confirmText
            )}
          </motion.button>
        </div>
      </div>
    </Modal>
  );
}
