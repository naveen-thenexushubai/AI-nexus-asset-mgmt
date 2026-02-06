import React, { useState, useEffect } from 'react';
import { employeeAPI, assetAPI } from '../services/api';
import LoadingSpinner from './LoadingSpinner';
import './Dashboard.css';

function Dashboard() {
  const [metrics, setMetrics] = useState({
    totalEmployees: 0,
    totalAssets: 0,
    assignedAssets: 0,
    availableAssets: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchDashboardMetrics();
  }, []);

  const fetchDashboardMetrics = async () => {
    try {
      setLoading(true);
      setError(null);

      // Fetch all data in parallel
      const [employees, assets] = await Promise.all([
        employeeAPI.getAll(),
        assetAPI.getAll(),
      ]);

      // Calculate metrics
      const totalEmployees = employees.length;
      const totalAssets = assets.length;
      const assignedAssets = assets.filter(asset => asset.status === 'ASSIGNED').length;
      const availableAssets = assets.filter(asset => asset.status === 'AVAILABLE').length;

      setMetrics({
        totalEmployees,
        totalAssets,
        assignedAssets,
        availableAssets,
      });
    } catch (err) {
      setError(err.message || 'Failed to load dashboard metrics');
      console.error('Error fetching dashboard metrics:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="dashboard">
        <div className="dashboard-header">
          <h1 className="system-title">Ai Nexus Asset Management System</h1>
          <p className="dashboard-subtitle">Loading your dashboard...</p>
        </div>
        <LoadingSpinner message="Loading dashboard metrics..." />
      </div>
    );
  }

  if (error) {
    return (
      <div className="dashboard">
        <div className="dashboard-header">
          <h1 className="system-title">Ai Nexus Asset Management System</h1>
          <p className="dashboard-subtitle">Something went wrong</p>
        </div>
        <div className="error">Error: {error}</div>
        <button onClick={fetchDashboardMetrics} className="retry-button">
          Retry
        </button>
      </div>
    );
  }

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h1 className="system-title">Ai Nexus Asset Management System</h1>
        <p className="dashboard-subtitle">Welcome to your asset management dashboard</p>
      </div>
      <div className="metrics-grid">
        <MetricCard
          title="Total Employees"
          value={metrics.totalEmployees}
          icon="👥"
          color="#4CAF50"
        />
        <MetricCard
          title="Total Assets"
          value={metrics.totalAssets}
          icon="💼"
          color="#2196F3"
        />
        <MetricCard
          title="Assigned Assets"
          value={metrics.assignedAssets}
          icon="✓"
          color="#FF9800"
        />
        <MetricCard
          title="Available Assets"
          value={metrics.availableAssets}
          icon="○"
          color="#9C27B0"
        />
      </div>
    </div>
  );
}

function MetricCard({ title, value, icon, color }) {
  return (
    <div className="metric-card" style={{ borderLeftColor: color }}>
      <div className="metric-icon" style={{ color }}>
        {icon}
      </div>
      <div className="metric-content">
        <div className="metric-title">{title}</div>
        <div className="metric-value">{value}</div>
      </div>
    </div>
  );
}

export default Dashboard;
