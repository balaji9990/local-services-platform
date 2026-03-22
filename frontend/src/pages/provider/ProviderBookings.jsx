import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Provider.css';

const ProviderBookings = () => {
    const [bookings, setBookings] = useState([]);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');
    const [loading, setLoading] = useState(true);
    const [cancelReason, setCancelReason] = useState('');
    const [showCancelForm, setShowCancelForm] = useState(null);
    const [showHoldForm, setShowHoldForm] = useState(null);
    const [holdData, setHoldData] = useState({ reason: '', hoursWorked: '' });

    const navigate = useNavigate();

    useEffect(() => {
        fetchBookings();
    }, []);

   const fetchBookings = async () => {
    try {
        const response = await api.get('/api/bookings/my/provider');
        console.log('Response:', response.data);
        console.log('Bookings:', response.data.data);
        setBookings(response.data.data);
    } catch (err) {
        console.log('Error:', err.response?.status, err.response?.data);
        setError('Failed to load bookings');
    } finally {
        setLoading(false);
    }
};
    const handleAccept = async (bookingId) => {
        try {
            await api.put(`/api/bookings/${bookingId}/accept`);
            setSuccess('Booking accepted');
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to accept booking');
        }
    };

    const handleStart = async (bookingId) => {
        try {
            await api.put(`/api/bookings/${bookingId}/start`);
            setSuccess('Job started');
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to start job');
        }
    };

    const handleCancel = async (bookingId) => {
        try {
            await api.put(`/api/bookings/${bookingId}/cancel/provider`, {
                reason: cancelReason
            });
            setSuccess('Booking cancelled');
            setShowCancelForm(null);
            setCancelReason('');
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to cancel booking');
        }
    };

    const handleHold = async (bookingId) => {
        try {
            await api.put(`/api/bookings/${bookingId}/hold/provider`, {
                reason: holdData.reason,
                hoursWorked: parseFloat(holdData.hoursWorked)
            });
            setSuccess('Booking put on hold');
            setShowHoldForm(null);
            setHoldData({ reason: '', hoursWorked: '' });
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to hold booking');
        }
    };

    const handleResume = async (bookingId) => {
        try {
            await api.put(`/api/bookings/${bookingId}/resume/provider`);
            setSuccess('Booking resumed');
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to resume booking');
        }
    };

    if (loading) return <div className="loading">Loading...</div>;

    return (
        <div>
            <nav className="navbar">
                <h1 className="nav-brand">Local Services</h1>
                <div className="nav-links">
                    <button className="nav-btn"
                        onClick={() => navigate('/provider/dashboard')}>
                        Dashboard
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/provider/profile')}>
                        My Profile
                    </button>
                </div>
            </nav>

            <div className="provider-bookings-container">
                <h2>My Jobs</h2>

                {success && <div className="success-message">{success}</div>}
                {error && <div className="error-message">{error}</div>}

                {bookings.length === 0 && (
                    <p className="empty-text">No jobs yet.</p>
                )}

                {bookings.map(booking => (
                    <div key={booking.id} className="booking-card">
                        <h3>{booking.title}</h3>
                        <span className={`status-badge status-${booking.status}`}>
                            {booking.status}
                        </span>
                        <p>👤 Customer: {booking.customerName}</p>
                        <p>🔧 Service: {booking.categoryName}</p>
                        <p>📍 Address: {booking.address}, {booking.city}</p>
                        <p>🕐 Scheduled: {new Date(booking.scheduledTime)
                            .toLocaleString()}</p>
                        <p>💰 Amount: ₹{booking.totalAmount}</p>

                        {booking.cancellationReason && (
                            <p>❌ Reason: {booking.cancellationReason}</p>
                        )}

                        <div className="booking-actions">
                            {/* Accept button */}
                            {booking.status === 'PENDING' && (
                                <button
                                    className="action-btn accept"
                                    onClick={() => handleAccept(booking.id)}>
                                    Accept
                                </button>
                            )}

                            {/* Start button */}
                            {booking.status === 'CONFIRMED' && (
                                <button
                                    className="action-btn start"
                                    onClick={() => handleStart(booking.id)}>
                                    Start Job
                                </button>
                            )}

                            {/* Hold button */}
                            {booking.status === 'IN_PROGRESS' && (
                                <button
                                    className="action-btn hold"
                                    onClick={() => setShowHoldForm(booking.id)}>
                                    Hold
                                </button>
                            )}

                            {/* Resume button */}
                            {booking.status === 'ON_HOLD' && (
                                <button
                                    className="action-btn resume"
                                    onClick={() => handleResume(booking.id)}>
                                    Resume
                                </button>
                            )}

                            {/* Cancel button */}
                            {(booking.status === 'PENDING' ||
                                booking.status === 'CONFIRMED') && (
                                <button
                                    className="action-btn cancel"
                                    onClick={() => setShowCancelForm(booking.id)}>
                                    Cancel
                                </button>
                            )}
                        </div>

                        {/* Cancel Form */}
                        {showCancelForm === booking.id && (
                            <div className="inline-form">
                                <input
                                    type="text"
                                    placeholder="Reason for cancellation"
                                    value={cancelReason}
                                    onChange={(e) => setCancelReason(e.target.value)}
                                />
                                <button
                                    className="action-btn cancel"
                                    onClick={() => handleCancel(booking.id)}>
                                    Confirm Cancel
                                </button>
                                <button
                                    className="action-btn resume"
                                    onClick={() => setShowCancelForm(null)}>
                                    Back
                                </button>
                            </div>
                        )}

                        {/* Hold Form */}
                        {showHoldForm === booking.id && (
                            <div className="inline-form">
                                <input
                                    type="text"
                                    placeholder="Reason for hold"
                                    value={holdData.reason}
                                    onChange={(e) => setHoldData({
                                        ...holdData,
                                        reason: e.target.value
                                    })}
                                />
                                <input
                                    type="number"
                                    placeholder="Hours worked today"
                                    value={holdData.hoursWorked}
                                    onChange={(e) => setHoldData({
                                        ...holdData,
                                        hoursWorked: e.target.value
                                    })}
                                />
                                <button
                                    className="action-btn hold"
                                    onClick={() => handleHold(booking.id)}>
                                    Confirm Hold
                                </button>
                                <button
                                    className="action-btn resume"
                                    onClick={() => setShowHoldForm(null)}>
                                    Back
                                </button>
                            </div>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
};

export default ProviderBookings;