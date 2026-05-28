import { create } from 'zustand';

export const useAuthStore = create((set) => ({
  user: null,
  accessToken: localStorage.getItem('accessToken') || null,
  refreshToken: localStorage.getItem('refreshToken') || null,
  isAuthenticated: !!localStorage.getItem('accessToken'),
  isLoading: false,
  error: null,

  login: (user, accessToken, refreshToken) => {
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('refreshToken', refreshToken);
    localStorage.setItem('user', JSON.stringify(user));
    set({ user, accessToken, refreshToken, isAuthenticated: true, error: null });
  },

  logout: () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
    set({ user: null, accessToken: null, refreshToken: null, isAuthenticated: false });
  },

  setLoading: (isLoading) => set({ isLoading }),
  setError: (error) => set({ error }),
  clearError: () => set({ error: null }),
}));

export const useContentStore = create((set) => ({
  contents: [],
  selectedContent: null,
  isLoading: false,
  error: null,
  pagination: { page: 0, size: 20, totalElements: 0 },

  setContents: (contents) => set({ contents }),
  setSelectedContent: (content) => set({ selectedContent: content }),
  addContent: (content) => set((state) => ({ contents: [content, ...state.contents] })),
  setLoading: (isLoading) => set({ isLoading }),
  setError: (error) => set({ error }),
  setPagination: (pagination) => set({ pagination }),
}));

export const useSchedulerStore = create((set) => ({
  scheduledPosts: [],
  selectedPost: null,
  isLoading: false,
  error: null,
  stats: { pending: 0, posted: 0, failed: 0 },

  setScheduledPosts: (posts) => set({ scheduledPosts: posts }),
  setSelectedPost: (post) => set({ selectedPost: post }),
  addScheduledPost: (post) => set((state) => ({ scheduledPosts: [post, ...state.scheduledPosts] })),
  updateScheduledPost: (id, updatedPost) =>
    set((state) => ({
      scheduledPosts: state.scheduledPosts.map((p) => (p.id === id ? updatedPost : p)),
    })),
  setLoading: (isLoading) => set({ isLoading }),
  setError: (error) => set({ error }),
  setStats: (stats) => set({ stats }),
}));

export const useAnalyticsStore = create((set) => ({
  analytics: [],
  latestAnalytics: null,
  isLoading: false,
  error: null,

  setAnalytics: (analytics) => set({ analytics }),
  setLatestAnalytics: (analytics) => set({ latestAnalytics: analytics }),
  setLoading: (isLoading) => set({ isLoading }),
  setError: (error) => set({ error }),
}));
