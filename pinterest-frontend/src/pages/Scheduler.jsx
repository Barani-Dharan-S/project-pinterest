import React, { useEffect, useState } from 'react';
import { contentService, schedulerService } from '../services/api';
import { useContentStore } from '../store/index';
import { LoadingSpinner, Toast } from '../components/Common';

export const Scheduler = () => {
  const [contents, setContents] = useState([]);
  const [scheduledPosts, setScheduledPosts] = useState([]);
  const [form, setForm] = useState({ contentId: '', scheduledAt: '' });
  const [isLoading, setIsLoading] = useState(false);
  const [toast, setToast] = useState(null);

  useEffect(() => {
    fetchContents();
    fetchScheduledPosts();
  }, []);

  const fetchContents = async () => {
    try {
      const res = await contentService.getUserContent(0, 50);
      setContents(res.data.content || res.data || []);
    } catch (err) {
      console.error('Failed to load contents', err);
    }
  };

  const fetchScheduledPosts = async () => {
    try {
      const res = await schedulerService.getScheduledPosts(0, 50);
      setScheduledPosts(res.data || []);
    } catch (err) {
      console.error('Failed to load scheduled posts', err);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSchedule = async (e) => {
    e.preventDefault();
    if (!form.contentId || !form.scheduledAt) {
      setToast({ type: 'error', message: 'Content and scheduled time are required' });
      return;
    }

    setIsLoading(true);
    try {
      const payload = { contentId: form.contentId, scheduledAt: form.scheduledAt };
      const res = await schedulerService.schedulePost(payload);
      setToast({ type: 'success', message: 'Post scheduled' });
      setForm({ contentId: '', scheduledAt: '' });
      fetchScheduledPosts();
    } catch (err) {
      setToast({ type: 'error', message: err.response?.data?.message || 'Failed to schedule' });
    } finally {
      setIsLoading(false);
    }
  };

  const handleCancel = async (id) => {
    try {
      await schedulerService.cancelPost(id);
      setToast({ type: 'success', message: 'Post cancelled' });
      fetchScheduledPosts();
    } catch (err) {
      setToast({ type: 'error', message: 'Failed to cancel' });
    }
  };

  return (
    <div className="p-8 max-w-6xl mx-auto">
      <h1 className="text-3xl font-bold mb-6">Scheduler</h1>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <h2 className="text-xl font-semibold mb-4">Schedule a Post</h2>
          <form onSubmit={handleSchedule} className="space-y-4">
            <div>
              <label className="block text-sm font-medium mb-2">Choose Content</label>
              <select name="contentId" value={form.contentId} onChange={handleChange} className="input">
                <option value="">-- Select generated content --</option>
                {contents.map((c) => (
                  <option key={c.id} value={c.id}>{c.title || c.id}</option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium mb-2">Scheduled Time</label>
              <input
                type="datetime-local"
                name="scheduledAt"
                value={form.scheduledAt}
                onChange={handleChange}
                className="input"
              />
            </div>

            <button type="submit" className="btn-primary" disabled={isLoading}>
              {isLoading ? <LoadingSpinner size="sm" /> : 'Schedule'}
            </button>
          </form>
        </div>

        <div className="card">
          <h2 className="text-xl font-semibold mb-4">Upcoming Posts</h2>
          <div className="space-y-3">
            {scheduledPosts.length === 0 && <p className="text-[--text-secondary]">No scheduled posts yet.</p>}
            {scheduledPosts.map((p) => (
              <div key={p.id} className="p-3 border rounded">
                <div className="flex justify-between">
                  <div>
                    <p className="font-semibold">{p.content?.title || p.contentId}</p>
                    <p className="text-sm text-[--text-secondary]">{new Date(p.scheduledAt).toLocaleString()}</p>
                  </div>
                  <div className="flex items-center gap-2">
                    <button onClick={() => handleCancel(p.id)} className="btn-danger">Cancel</button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {toast && <Toast {...toast} onClose={() => setToast(null)} />}
    </div>
  );
};

export default Scheduler;
