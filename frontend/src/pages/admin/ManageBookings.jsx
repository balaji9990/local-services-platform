import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Admin.css';

const ManageBookings = () => {
    const [bookings, setBookings] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [filter, setFilter] = useState('ALL');

    const navigate = useNavigate();

    useEffect(() => {
        fetchBookings();
    }, []);

    const fetchBookings = async () => {
        try {
            const response = await api.get('/api/admin/bookings/all');
            setBookings(response.data.data);
        } catch (err) {
            setError('Failed to load bookings');
        } finally {
            setLoading(false);
        }
    };

    const filteredBookings = bookings.filter(b => {
        if (filter === 'ALL') return true;
        return b.status === filter;
    });

    if (loading) return <div className="loading">Loading...</div>;

    return (
        <div>
            <nav className="navbar">
                <h1 className="nav-brand">Admin Panel</h1>
                <div className="nav-links">
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/dashboard')}>
                        Dashboard
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/providers')}>
                        Providers
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/earnings')}>
                        Earnings
                    </button>
                </div>
            </nav>

            <div className="manage-container">
                <h2>Manage Bookings</h2>

                {error && <div className="error-message">{error}</div>}

                {/* Filter Bar */}
                <div className="filter-bar">
                    <select
                        value={filter}
                        onChange={(e) => setFilter(e.target.value)}>
                        <option value="ALL">All Bookings</option>
                        <option value="PENDING">Pending</option>
                        <option value="CONFIRMED">Confirmed</option>
                        <option value="IN_PROGRESS">In Progress</option>
                        <option value="COMPLETED">Completed</option>
                        <option value="CANCELLED">Cancelled</option>
                    </select>
                    <span style={{ color: '#666', padding: '10px' }}>
                        Total: {filteredBookings.length}
                    </span>
                </div>

                {filteredBookings.length === 0 && (
                    <p className="empty-text">No bookings found.</p>
                )}

                {filteredBookings.map(booking => (
                    <div key={booking.id} className="booking-card">
                        <h3>{booking.title}</h3>
                        <span className={`status-badge status-${booking.status}`}>
                            {booking.status}
                        </span>
                        <p>👤 Customer: {booking.customerName}</p>
                        <p>👷 Provider: {booking.providerName}</p>
                        <p>🔧 Service: {booking.categoryName}</p>
                        <p>📍 {booking.address}, {booking.city}</p>
                        <p>🕐 Scheduled: {new Date(booking.scheduledTime)
                            .toLocaleString()}</p>
                        <p>💰 Amount: ₹{booking.totalAmount}</p>
                        {booking.cancellationReason && (
                            <p>❌ Cancel Reason: {booking.cancellationReason}</p>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
};

export default ManageBookings;