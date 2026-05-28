import React from 'react';
import { AlertCircle, CheckCircle, AlertTriangle, Info } from 'lucide-react';

export const Toast = ({ type = 'info', message, onClose }) => {
  React.useEffect(() => {
    const timer = setTimeout(onClose, 3000);
    return () => clearTimeout(timer);
  }, [onClose]);

  const typeConfig = {
    success: { icon: CheckCircle, bg: 'bg-green-900', border: 'border-green-700' },
    error: { icon: AlertCircle, bg: 'bg-red-900', border: 'border-red-700' },
    warning: { icon: AlertTriangle, bg: 'bg-yellow-900', border: 'border-yellow-700' },
    info: { icon: Info, bg: 'bg-blue-900', border: 'border-blue-700' },
  };

  const config = typeConfig[type];
  const Icon = config.icon;

  return (
    <div className={`fixed top-4 right-4 ${config.bg} border ${config.border} text-white px-4 py-3 rounded-lg flex items-center gap-3 animate-slide-in`}>
      <Icon size={20} />
      <span>{message}</span>
    </div>
  );
};

export const LoadingSpinner = ({ size = 'md' }) => {
  const sizeClasses = {
    sm: 'w-4 h-4',
    md: 'w-8 h-8',
    lg: 'w-12 h-12',
  };

  return (
    <div className={`${sizeClasses[size]} border-4 border-[--bg-tertiary] border-t-[--accent-primary] rounded-full animate-spin`} />
  );
};

export const Skeleton = ({ width = 'w-full', height = 'h-4', className = '' }) => (
  <div className={`skeleton ${width} ${height} ${className}`} />
);

export const Avatar = ({ name, size = 'md' }) => {
  const sizeClasses = {
    sm: 'w-8 h-8 text-xs',
    md: 'w-10 h-10 text-sm',
    lg: 'w-12 h-12 text-base',
  };

  return (
    <div className={`${sizeClasses[size]} rounded-full bg-[--accent-primary] flex items-center justify-center text-white font-bold`}>
      {name}
    </div>
  );
};

export const Modal = ({ isOpen, title, children, onClose, actions }) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div className="glass-lg w-full max-w-md mx-4">
        <div className="flex justify-between items-center mb-4">
          <h2 className="text-xl font-bold">{title}</h2>
          <button onClick={onClose} className="text-[--text-secondary] hover:text-[--text-primary]">
            ✕
          </button>
        </div>
        <div className="mb-4">{children}</div>
        {actions && <div className="flex gap-3 justify-end">{actions}</div>}
      </div>
    </div>
  );
};
