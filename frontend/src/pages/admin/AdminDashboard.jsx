import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axios';
import './Admin.css';

const AdminDashboard = () => {
    const [earnings, setEarnings] = useState(null);
    const [pendingProviders, setPendingProviders] = useState([]);
    const [loading, setLoading] = useState(true);

    const { user, logout } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        fetchData();
    }, []);

    const fetchData = async () => {
        try {
            const [earningsRes, pendingRes] = await Promise.all([
                api.get('/api/admin/earnings'),
                api.get('/api/admin/providers/pending')
            ]);
            setEarnings(earningsRes.data.data);
            setPendingProviders(pendingRes.data.data);
        } catch (err) {
            console.error('Failed to load dashboard data');
        } finally {
            setLoading(false);
        }
    };

    if (loading) return <div className="loading">Loading...</div>;

    return (
        <div>
            <nav className="navbar">
                <h1 className="nav-brand">Admin Panel</h1>
                <div className="nav-links">
                    <span className="nav-user">Hi, {user?.name}</span>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/providers')}>
                        Providers
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/bookings')}>
                        Bookings
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/earnings')}>
                        Earnings
                    </button>
                    <button className="nav-btn logout"
                        onClick={logout}>
                        Logout
                    </button>
                </div>
            </nav>

            <div className="admin-container">
                <h2>Dashboard</h2>

                {/* Stats */}
                {earnings && (
                    <div className="stats-grid">
                        <div className="stat-card">
                            <h3>{earnings.totalBookings}</h3>
                            <p>Total Bookings</p>
                        </div>
                        <div className="stat-card confirmed">
                            <h3>{earnings.completedBookings}</h3>
                            <p>Completed</p>
                        </div>
                        <div className="stat-card cancelled">
                            <h3>{earnings.cancelledBookings}</h3>
                            <p>Cancelled</p>
                        </div>
                        <div className="stat-card earnings">
                            <h3>₹{earnings.totalEarnings.toFixed(2)}</h3>
                            <p>Total Earnings</p>
                        </div>
                    </div>
                )}

                {/* Pending Providers */}
                <div className="recent-section">
                    <h3>Pending Verifications ({pendingProviders.length})</h3>
                    {pendingProviders.length === 0 && (
                        <p className="empty-text">No pending verifications.</p>
                    )}
                    {pendingProviders.slice(0, 3).map(provider => (
                        <div key={provider.id} className="pending-item">
                            <div>
                                <h4>{provider.providerName}</h4>
                                <p>{provider.categoryName} → {provider.city}</p>
                            </div>
                            <button
                                className="nav-btn"
                                onClick={() => navigate('/admin/providers')}>
                                Review
                            </button>
                        </div>
                    ))}
                    {pendingProviders.length > 0 && (
                        <button
                            className="view-all-btn"
                            onClick={() => navigate('/admin/providers')}>
                            View All Pending
                        </button>
                    )}
                </div>
            </div>
        </div>
    );
};

export default AdminDashboard;