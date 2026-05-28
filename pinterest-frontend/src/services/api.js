import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor
apiClient.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    const originalRequest = error.config;

    // Handle 401 Unauthorized
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        const refreshToken = localStorage.getItem('refreshToken');
        if (refreshToken) {
          const response = await axios.post(`${API_BASE_URL}/auth/refresh-token`, {
            refreshToken,
          });

          const { access_token, refresh_token } = response.data.data;
          localStorage.setItem('accessToken', access_token);
          localStorage.setItem('refreshToken', refresh_token);

          originalRequest.headers.Authorization = `Bearer ${access_token}`;
          return apiClient(originalRequest);
        }
      } catch (err) {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        window.location.href = '/login';
      }
    }

    return Promise.reject(error);
  }
);

export const authService = {
  register: (data) => apiClient.post('/auth/register', data),
  login: (data) => apiClient.post('/auth/login', data),
  refreshToken: (refreshToken) =>
    apiClient.post('/auth/refresh-token', { refreshToken }),
};

export const contentService = {
  generateContent: (data) => apiClient.post('/content/generate', data),
  getUserContent: (page = 0, size = 20) =>
    apiClient.get(`/content?page=${page}&size=${size}`),
  getContentByNiche: (niche, page = 0, size = 20) =>
    apiClient.get(`/content/niche/${niche}?page=${page}&size=${size}`),
  approveContent: (contentId) => apiClient.post(`/content/${contentId}/approve`),
  rejectContent: (contentId) => apiClient.post(`/content/${contentId}/reject`),
};

export const schedulerService = {
  schedulePost: (data) => apiClient.post('/scheduler', data),
  getScheduledPosts: (page = 0, size = 20) =>
    apiClient.get(`/scheduler?page=${page}&size=${size}`),
  getPostsByStatus: (status, page = 0, size = 20) =>
    apiClient.get(`/scheduler/status/${status}?page=${page}&size=${size}`),
  cancelPost: (postId) => apiClient.delete(`/scheduler/${postId}`),
  reschedulePost: (postId, newScheduledAt) =>
    apiClient.put(`/scheduler/${postId}/reschedule?newScheduledAt=${newScheduledAt}`),
  getPostCountByStatus: (status) =>
    apiClient.get(`/scheduler/stats/total?status=${status}`),
};

export const analyticsService = {
  getUserAnalytics: (page = 0, size = 30) =>
    apiClient.get(`/analytics?page=${page}&size=${size}`),
  getLatestAnalytics: () => apiClient.get('/analytics/latest'),
  getAnalyticsByDate: (date) => apiClient.get(`/analytics/date?date=${date}`),
};

export const settingsService = {
  getProfile: () => apiClient.get('/settings/profile'),
  updateProfile: (payload) => apiClient.put('/settings/profile', payload),
  getPinterestAccounts: (page = 0, size = 20) =>
    apiClient.get(`/settings/pinterest-accounts?page=${page}&size=${size}`),
  addPinterestAccount: (payload) => apiClient.post('/settings/pinterest-accounts', payload),
  deactivatePinterestAccount: (accountId) => apiClient.delete(`/settings/pinterest-accounts/${accountId}`),
};

export const promptService = {
  getPromptTemplates: () => apiClient.get('/prompts'),
  createPromptTemplate: (payload) => apiClient.post('/prompts', payload),
  updatePromptTemplate: (promptId, payload) => apiClient.put(`/prompts/${promptId}`, payload),
  deactivatePromptTemplate: (promptId) => apiClient.delete(`/prompts/${promptId}`),
};

export default apiClient;
