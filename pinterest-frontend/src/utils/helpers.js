export const formatDate = (date) => {
  return new Date(date).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
};

export const formatDateTime = (date) => {
  return new Date(date).toLocaleString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
};

export const formatCurrency = (value) => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(value);
};

export const truncateText = (text, length = 100) => {
  if (!text) return '';
  return text.length > length ? text.substring(0, length) + '...' : text;
};

export const isValidEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email);
};

export const getInitials = (firstName, lastName) => {
  return `${firstName?.charAt(0) || ''}${lastName?.charAt(0) || ''}`.toUpperCase();
};

export const getStatusColor = (status) => {
  const statusMap = {
    DRAFT: 'bg-gray-500',
    PENDING: 'bg-yellow-500',
    POSTED: 'bg-green-500',
    FAILED: 'bg-red-500',
    RETRY: 'bg-orange-500',
    CANCELLED: 'bg-gray-400',
    APPROVED: 'bg-green-500',
    REJECTED: 'bg-red-500',
  };
  return statusMap[status] || 'bg-gray-500';
};

export const getStatusTextColor = (status) => {
  const statusMap = {
    DRAFT: 'text-gray-400',
    PENDING: 'text-yellow-400',
    POSTED: 'text-green-400',
    FAILED: 'text-red-400',
    RETRY: 'text-orange-400',
    CANCELLED: 'text-gray-300',
    APPROVED: 'text-green-400',
    REJECTED: 'text-red-400',
  };
  return statusMap[status] || 'text-gray-400';
};
