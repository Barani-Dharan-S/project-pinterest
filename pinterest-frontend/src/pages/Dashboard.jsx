import React, { useEffect, useState } from 'react';
import { BarChart, Bar, LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { analyticsService } from '../services/api';
import { useAnalyticsStore } from '../store/index';
import { LoadingSpinner, Skeleton } from '../components/Common';

export const Dashboard = () => {
  const { latestAnalytics, setLatestAnalytics, isLoading, setLoading } = useAnalyticsStore();
  const [chartData, setChartData] = useState([]);

  useEffect(() => {
    fetchAnalytics();
  }, []);

  const fetchAnalytics = async () => {
    setLoading(true);
    try {
      const response = await analyticsService.getLatestAnalytics();
      setLatestAnalytics(response.data);
      
      // Generate mock chart data
      const mockData = Array.from({ length: 7 }, (_, i) => ({
        day: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'][i],
        posts: Math.floor(Math.random() * 20),
        engagement: Math.floor(Math.random() * 100),
      }));
      setChartData(mockData);
    } catch (error) {
      console.error('Failed to fetch analytics:', error);
    } finally {
      setLoading(false);
    }
  };

  const StatCard = ({ title, value, icon: Icon, trend }) => (
    <div className="card">
      <div className="flex justify-between items-start">
        <div>
          <p className="text-[--text-secondary] text-sm">{title}</p>
          <p className="text-2xl font-bold mt-2">{value}</p>
          {trend && <p className={`text-xs mt-1 ${trend > 0 ? 'text-green-400' : 'text-red-400'}`}>
            {trend > 0 ? '↑' : '↓'} {Math.abs(trend)}%
          </p>}
        </div>
        <Icon size={24} className="text-[--accent-primary]" />
      </div>
    </div>
  );

  if (isLoading) return <div className="p-8"><LoadingSpinner /></div>;

  return (
    <div className="p-8">
      <h1 className="text-3xl font-bold mb-8">Dashboard</h1>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        <StatCard 
          title="Total Posts" 
          value={latestAnalytics?.totalPosts || 0}
          trend={5}
        />
        <StatCard 
          title="Total Engagement" 
          value={latestAnalytics?.totalEngagement || 0}
          trend={12}
        />
        <StatCard 
          title="Avg Engagement Rate" 
          value={`${(latestAnalytics?.averageEngagementRate || 0).toFixed(1)}%`}
          trend={3}
        />
        <StatCard 
          title="API Costs" 
          value={`$${(latestAnalytics?.apiUsageCost || 0).toFixed(2)}`}
          trend={-2}
        />
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div className="card">
          <h2 className="text-xl font-bold mb-4">Posts This Week</h2>
          <ResponsiveContainer width="100%" height={300}>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="day" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="posts" fill="#3b82f6" />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h2 className="text-xl font-bold mb-4">Engagement Trend</h2>
          <ResponsiveContainer width="100%" height={300}>
            <LineChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="day" />
              <YAxis />
              <Tooltip />
              <Line type="monotone" dataKey="engagement" stroke="#10b981" strokeWidth={2} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
};
