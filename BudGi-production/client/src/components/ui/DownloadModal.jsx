import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { createPortal } from 'react-dom';
import {
  Download,
  Github,
  CheckCircle,
  Smartphone,
  ExternalLink,
  X,
  QrCode,
  ShieldCheck,
} from 'lucide-react';
import Icon3D from './Icon3D';
import './DownloadModal.css';

const LATEST_VERSION = 'v1.4.6';
const APK_DOWNLOAD_URL = 'https://github.com/BudGI-Team/BudGi/releases/latest/download/BudGi.apk';
const RELEASES_PAGE_URL = 'https://github.com/BudGI-Team/BudGi/releases';

export default function DownloadModal({ isOpen, onClose }) {
  const [downloadState, setDownloadState] = useState('idle'); // idle | preparing | started
  const [showQr, setShowQr] = useState(false);

  if (typeof document === 'undefined') return null;

  const handleDownload = () => {
    if (downloadState === 'preparing') return;
    setDownloadState('preparing');
    setTimeout(() => {
      const link = document.createElement('a');
      link.href = APK_DOWNLOAD_URL;
      link.download = 'BudGi-v1.4.6.apk';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      setDownloadState('started');
    }, 320);
  };

  return createPortal(
    <AnimatePresence>
      {isOpen && (
        <motion.div
          className="download-modal-backdrop"
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          transition={{ duration: 0.22 }}
          onClick={(e) => e.target === e.currentTarget && onClose()}
        >
          <motion.div
            className="download-modal-container"
            initial={{ opacity: 0, scale: 0.94, y: 18, filter: 'blur(10px)' }}
            animate={{ opacity: 1, scale: 1, y: 0, filter: 'blur(0px)' }}
            exit={{ opacity: 0, scale: 0.95, y: 12, filter: 'blur(8px)' }}
            transition={{ duration: 0.3, ease: [0.22, 1, 0.36, 1] }}
          >
            {/* Header */}
            <div className="download-modal-header">
              <div className="download-modal-brand">
                <Icon3D icon={Smartphone} variant="slate" size="md" />
                <div>
                  <div className="download-title-row">
                    <h3 className="download-modal-title">BudGi for Android</h3>
                    <span className="download-version-badge">{LATEST_VERSION}</span>
                  </div>
                  <p className="download-modal-sub">Official Native Release</p>
                </div>
              </div>
              <motion.button
                whileTap={{ scale: 0.88 }}
                className="download-modal-close"
                onClick={onClose}
                aria-label="Close download modal"
              >
                <X size={16} />
              </motion.button>
            </div>

            {/* Body */}
            <div className="download-modal-body">
              <div className="download-feature-note">
                <ShieldCheck size={16} className="download-note-icon" />
                <span>
                  <strong>In-App Updates:</strong> Future releases upgrade cleanly in-place without losing your data.
                </span>
              </div>

              <motion.button
                whileTap={{ scale: 0.97 }}
                className={`download-btn-primary ${downloadState === 'preparing' ? 'is-btn-loading' : ''}`}
                onClick={handleDownload}
                disabled={downloadState === 'preparing'}
                id="direct-apk-download-btn"
              >
                {downloadState === 'preparing' ? (
                  <>
                    <span className="ui-btn-spinner" />
                    <span>Preparing BudGi.apk…</span>
                  </>
                ) : (
                  <>
                    <Download size={17} />
                    <span>{downloadState === 'started' ? 'Download started — Tap to retry' : 'Download APK'}</span>
                  </>
                )}
              </motion.button>

              <AnimatePresence>
                {downloadState === 'started' && (
                  <motion.div
                    className="download-started-alert"
                    initial={{ opacity: 0, height: 0 }}
                    animate={{ opacity: 1, height: 'auto' }}
                    exit={{ opacity: 0, height: 0 }}
                  >
                    <CheckCircle size={15} />
                    <span>Download started. Check your device notifications to install.</span>
                  </motion.div>
                )}
              </AnimatePresence>

              <div className="download-protect-box">
                <div className="download-protect-title">
                  <ShieldCheck size={14} />
                  <span>Verified Safe · On-Device Financial Sandbox</span>
                </div>
                <p>
                  Because BudGi parses bank SMS locally without cloud upload, Play Protect may show a standard direct-APK notice. Tap <strong>&ldquo;More details&rdquo; → &ldquo;Install anyway&rdquo;</strong>.
                </p>
              </div>

              <div className="download-secondary-row">
                <a
                  href={RELEASES_PAGE_URL}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="download-btn-secondary"
                  id="github-releases-btn"
                >
                  <Github size={15} />
                  <span>GitHub Releases</span>
                  <ExternalLink size={12} />
                </a>

                <button
                  type="button"
                  className="download-btn-secondary"
                  onClick={() => setShowQr((s) => !s)}
                >
                  <QrCode size={15} />
                  <span>{showQr ? 'Hide QR' : 'Scan QR'}</span>
                </button>
              </div>

              <AnimatePresence>
                {showQr && (
                  <motion.div
                    className="download-qr-box"
                    initial={{ opacity: 0, height: 0 }}
                    animate={{ opacity: 1, height: 'auto' }}
                    exit={{ opacity: 0, height: 0 }}
                  >
                    <img
                      src={`https://api.qrserver.com/v1/create-qr-code/?size=140x140&data=${encodeURIComponent(
                        APK_DOWNLOAD_URL
                      )}&color=255-255-255&bgcolor=19-22-28`}
                      alt="Scan to Download BudGi APK"
                      className="download-qr-img"
                    />
                    <span className="download-qr-label">
                      Scan with your phone camera to download directly
                    </span>
                  </motion.div>
                )}
              </AnimatePresence>

              <div className="download-footer-meta">
                <span>Android 8.0+</span>
                <span>·</span>
                <span>Free</span>
                <span>·</span>
                <span>Verified Clean</span>
              </div>
            </div>
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>,
    document.body
  );
}
