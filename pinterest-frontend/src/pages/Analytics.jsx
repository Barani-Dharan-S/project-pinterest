import React, { useEffect, useState } from 'react';
import { analyticsService } from '../services/api';
import { LoadingSpinner } from '../components/Common';
import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip } from 'recharts';

export const Analytics = () => {
  const [data, setData] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [range, setRange] = useState({ from: '', to: '' });

  useEffect(() => {
    fetchLatest();
  }, []);

  const fetchLatest = async () => {
    setIsLoading(true);
    try {
      const res = await analyticsService.getUserAnalytics(0, 30);
      setData(res.data || res.data.items || []);
    } catch (err) {
      console.error(err);
    } finally {
      setIsLoading(false);
    }
  };

  const handleFilter = async () => {
    setIsLoading(true);
    try {
      // If date range provided, call date endpoint for single day
      if (range.from && range.to) {
        // Backend has date endpoint per day - use client-side filter for now
        const res = await analyticsService.getUserAnalytics(0, 100);
        const items = res.data || [];
        const filtered = items.filter((it) => {
          const d = new Date(it.metricDate).getTime();
          return d >= new Date(range.from).getTime() && d <= new Date(range.to).getTime();
        });
        setData(filtered);
      } else {
        fetchLatest();
      }
    } catch (err) {
      console.error(err);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="p-8 max-w-6xl mx-auto">
      <h1 className="text-3xl font-bold mb-6">Analytics</h1>

      <div className="card mb-6">
        <div className="flex gap-3 items-center">
          <input type="date" className="input" value={range.from} onChange={(e) => setRange((p) => ({ ...p, from: e.target.value }))} />
          <input type="date" className="input" value={range.to} onChange={(e) => setRange((p) => ({ ...p, to: e.target.value }))} />
          <button onClick={handleFilter} className="btn-primary">Filter</button>
        </div>
      </div>

      {isLoading ? (
        <LoadingSpinner />
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="card">
            <h2 className="text-xl font-semibold mb-4">Engagement Over Time</h2>
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={data}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="metricDate" />
                <YAxis />
                <Tooltip />
                <Line type="monotone" dataKey="totalEngagement" stroke="#10b981" />
              </LineChart>
            </ResponsiveContainer>
          </div>

          <div className="card">
            <h2 className="text-xl font-semibold mb-4">Posts vs Success</h2>
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={data}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="metricDate" />
                <YAxis />
                <Tooltip />
                <Line type="monotone" dataKey="totalPosts" stroke="#3b82f6" />
                <Line type="monotone" dataKey="successfulPosts" stroke="#f97316" />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>
      )}
    </div>
  );
};

export default Analytics;
