import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Customer.css';

const MyBookings = () => {
    const [bookings, setBookings] = useState([]);
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(true);
    const [cancelReason, setCancelReason] = useState('');
    const [showCancelForm, setShowCancelForm] = useState(null);
    const [showHoldForm, setShowHoldForm] = useState(null);
    const [holdData, setHoldData] = useState({ reason: '', hoursWorked: '' });
    const [success, setSuccess] = useState('');

    const navigate = useNavigate();

    useEffect(() => {
        fetchBookings();
    }, []);

    const fetchBookings = async () => {
        try {
            const response = await api.get('/api/bookings/my/customer');
            setBookings(response.data.data);
        } catch (err) {
            setError('Failed to load bookings');
        } finally {
            setLoading(false);
        }
    };

    const handleComplete = async (bookingId) => {
        try {
            await api.put(`/api/bookings/${bookingId}/complete`);
            setSuccess('Booking marked as completed');
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to complete booking');
        }
    };

    const handleCancel = async (bookingId) => {
        try {
            await api.put(`/api/bookings/${bookingId}/cancel/customer`, {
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
            await api.put(`/api/bookings/${bookingId}/hold/customer`, {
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
            await api.put(`/api/bookings/${bookingId}/resume/customer`);
            setSuccess('Booking resumed');
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to resume booking');
        }
    };

    const handlePayFinal = async (bookingId) => {
        try {
            // Create final payment
            const response = await api.post(`/api/payments/final/${bookingId}`);
            const paymentId = response.data.data.id;

            // Pay final payment
            await api.put(`/api/payments/${paymentId}/pay-final`);
            setSuccess('Payment successful');
            fetchBookings();
        } catch (err) {
            setError(err.response?.data?.message || 'Payment failed');
        }
    };

    if (loading) return <div className="loading">Loading...</div>;

    return (
        <div>
            <nav className="navbar">
                <h1 className="nav-brand">Local Services</h1>
                <div className="nav-links">
                    <button className="nav-btn"
                        onClick={() => navigate('/home')}>
                        Home
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/search')}>
                        Find Services
                    </button>
                </div>
            </nav>

            <div className="bookings-container">
                <h2>My Bookings</h2>

                {success && <div className="success-message">{success}</div>}
                {error && <div className="error-message">{error}</div>}

                {bookings.length === 0 && (
                    <div className="empty-state">
                        <p>No bookings yet.</p>
                        <button
                            className="auth-btn"
                            onClick={() => navigate('/search')}>
                            Book a Service
                        </button>
                    </div>
                )}

                {bookings.map(booking => (
                    <div key={booking.id} className="booking-card">
                        <h3>{booking.title}</h3>
                        <span className={`status-badge status-${booking.status}`}>
                            {booking.status}
                        </span>
                        <p>👷 Provider: {booking.providerName}</p>
                        <p>🔧 Service: {booking.categoryName}</p>
                        <p>📍 Address: {booking.address}</p>
                        <p>🕐 Scheduled: {new Date(booking.scheduledTime)
                            .toLocaleString()}</p>
                        <p>💰 Amount: ₹{booking.totalAmount}</p>

                        {booking.cancellationReason && (
                            <p>❌ Reason: {booking.cancellationReason}</p>
                        )}

                        <div className="booking-actions">
                            {/* Complete button */}
                            {booking.status === 'IN_PROGRESS' && (
                                <button
                                    className="action-btn complete"
                                    onClick={() => handleComplete(booking.id)}>
                                    Mark Done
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

                            {/* Pay button */}
                            {booking.status === 'COMPLETED' && (
                                <button
                                    className="action-btn pay"
                                    onClick={() => handlePayFinal(booking.id)}>
                                    Pay Now
                                </button>
                            )}

                            {/* Cancel button */}
                            {(booking.status === 'PENDING' ||
                                booking.status === 'CONFIRMED' ||
                                booking.status === 'IN_PROGRESS') && (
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

export default MyBookings;