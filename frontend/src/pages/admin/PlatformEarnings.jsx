import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Admin.css';

const PlatformEarnings = () => {
    const [earnings, setEarnings] = useState(null);
    const [payments, setPayments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    const navigate = useNavigate();

    useEffect(() => {
        fetchData();
    }, []);

    const fetchData = async () => {
        try {
            const [earningsRes, paymentsRes] = await Promise.all([
                api.get('/api/admin/earnings'),
                api.get('/api/admin/payments/all')
            ]);
            setEarnings(earningsRes.data.data);
            setPayments(paymentsRes.data.data);
        } catch (err) {
            setError('Failed to load earnings data');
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
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/dashboard')}>
                        Dashboard
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/providers')}>
                        Providers
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/bookings')}>
                        Bookings
                    </button>
                </div>
            </nav>

            <div className="earnings-container">
                <h2>Platform Earnings</h2>

                {error && <div className="error-message">{error}</div>}

                {/* Earnings Summary */}
                {earnings && (
                    <div className="earnings-grid">
                        <div className="earnings-card">
                            <h3>₹{earnings.totalEarnings.toFixed(2)}</h3>
                            <p>Total Earnings</p>
                        </div>
                        <div className="earnings-card">
                            <h3>₹{earnings.pendingEarnings.toFixed(2)}</h3>
                            <p>Pending Earnings</p>
                        </div>
                        <div className="earnings-card">
                            <h3>{earnings.totalBookings}</h3>
                            <p>Total Bookings</p>
                        </div>
                        <div className="earnings-card">
                            <h3>{earnings.completedBookings}</h3>
                            <p>Completed Bookings</p>
                        </div>
                        <div className="earnings-card">
                            <h3>{earnings.cancelledBookings}</h3>
                            <p>Cancelled Bookings</p>
                        </div>
                        <div className="earnings-card">
                            <h3>{payments.length}</h3>
                            <p>Total Transactions</p>
                        </div>
                    </div>
                )}

                {/* Payment Transactions */}
                <div className="recent-section">
                    <h3>All Transactions</h3>
                    {payments.length === 0 && (
                        <p className="empty-text">No transactions yet.</p>
                    )}
                    {payments.map(payment => (
                        <div key={payment.id} className="booking-card">
                            <p><strong>Payment ID:</strong> #{payment.id}</p>
                            <p><strong>Type:</strong> {payment.paymentType}</p>
                            <p><strong>Amount:</strong> ₹{payment.amount}</p>
                            <p><strong>Commission:</strong>
                                ₹{payment.platformCommission.toFixed(2)}
                            </p>
                            <p><strong>Provider Amount:</strong>
                                ₹{payment.providerAmount.toFixed(2)}
                            </p>
                            <p><strong>Status:</strong>
                                <span className={`status-badge status-${payment.paymentStatus}`}>
                                    {payment.paymentStatus}
                                </span>
                            </p>
                            {payment.paidAt && (
                                <p><strong>Paid At:</strong>
                                    {new Date(payment.paidAt).toLocaleString()}
                                </p>
                            )}
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
};

export default PlatformEarnings;