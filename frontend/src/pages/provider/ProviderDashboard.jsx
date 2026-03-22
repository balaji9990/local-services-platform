import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axios';
import './Provider.css';

const ProviderDashboard = () => {
    const [stats, setStats] = useState({
        total: 0,
        pending: 0,
        confirmed: 0,
        completed: 0
    });
    const [recentBookings, setRecentBookings] = useState([]);
    const [loading, setLoading] = useState(true);

    const { user, logout } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        fetchBookings();
    }, []);

    const fetchBookings = async () => {
        try {
            const response = await api.get('/api/bookings/my/provider');
            const bookings = response.data.data;

            setStats({
                total: bookings.length,
                pending: bookings.filter(b => b.status === 'PENDING').length,
                confirmed: bookings.filter(b => b.status === 'CONFIRMED').length,
                completed: bookings.filter(b => b.status === 'COMPLETED').length
            });

            setRecentBookings(bookings.slice(0, 5));
        } catch (err) {
            console.error('Failed to load bookings');
        } finally {
            setLoading(false);
        }
    };

    if (loading) return <div className="loading">Loading...</div>;

    return (
        <div>
            <nav className="navbar">
                <h1 className="nav-brand">Local Services</h1>
                <div className="nav-links">
                    <span className="nav-user">Hi, {user?.name}</span>
                    <button className="nav-btn"
                        onClick={() => navigate('/provider/bookings')}>
                        My Jobs
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/provider/profile')}>
                        My Profile
                    </button>
                    <button className="nav-btn logout"
                        onClick={logout}>
                        Logout
                    </button>
                </div>
            </nav>

            <div className="dashboard-container">
                <h2>Dashboard</h2>

                <div className="stats-grid">
                    <div className="stat-card">
                        <h3>{stats.total}</h3>
                        <p>Total Jobs</p>
                    </div>
                    <div className="stat-card pending">
                        <h3>{stats.pending}</h3>
                        <p>Pending</p>
                    </div>
                    <div className="stat-card confirmed">
                        <h3>{stats.confirmed}</h3>
                        <p>Confirmed</p>
                    </div>
                    <div className="stat-card completed">
                        <h3>{stats.completed}</h3>
                        <p>Completed</p>
                    </div>
                </div>

                <div className="recent-section">
                    <h3>Recent Bookings</h3>
                    {recentBookings.length === 0 && (
                        <p className="empty-text">No bookings yet.</p>
                    )}
                    {recentBookings.map(booking => (
                        <div key={booking.id} className="booking-item">
                            <div>
                                <h4>{booking.title}</h4>
                                <p>{booking.customerName} → {booking.city}</p>
                            </div>
                            <span className={`status-badge status-${booking.status}`}>
                                {booking.status}
                            </span>
                        </div>
                    ))}
                    <button
                        className="view-all-btn"
                        onClick={() => navigate('/provider/bookings')}>
                        View All Jobs
                    </button>
                </div>
            </div>
        </div>
    );
};

export default ProviderDashboard;