import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Admin.css';

const ManageProviders = () => {
    const [providers, setProviders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');
    const [filter, setFilter] = useState('ALL');
    const [rejectReason, setRejectReason] = useState('');
    const [showRejectForm, setShowRejectForm] = useState(null);

    const navigate = useNavigate();

    useEffect(() => {
        fetchProviders();
    }, []);

    const fetchProviders = async () => {
        try {
            const response = await api.get('/api/admin/providers/all');
            setProviders(response.data.data);
        } catch (err) {
            setError('Failed to load providers');
        } finally {
            setLoading(false);
        }
    };

    const handleApprove = async (providerId) => {
        try {
            await api.put(`/api/admin/providers/${providerId}/verify`, {
                status: 'APPROVED'
            });
            setSuccess('Provider approved successfully');
            fetchProviders();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to approve');
        }
    };

    const handleReject = async (providerId) => {
        if (!rejectReason.trim()) {
            setError('Please enter rejection reason');
            return;
        }
        try {
            await api.put(`/api/admin/providers/${providerId}/verify`, {
                status: 'REJECTED',
                rejectionReason: rejectReason
            });
            setSuccess('Provider rejected');
            setShowRejectForm(null);
            setRejectReason('');
            fetchProviders();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to reject');
        }
    };

    const filteredProviders = providers.filter(p => {
        if (filter === 'ALL') return true;
        return p.verificationStatus === filter;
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
                        onClick={() => navigate('/admin/bookings')}>
                        Bookings
                    </button>
                    <button className="nav-btn"
                        onClick={() => navigate('/admin/earnings')}>
                        Earnings
                    </button>
                </div>
            </nav>

            <div className="manage-container">
                <h2>Manage Providers</h2>

                {success && <div className="success-message">{success}</div>}
                {error && <div className="error-message">{error}</div>}

                {/* Filter Bar */}
                <div className="filter-bar">
                    <select
                        value={filter}
                        onChange={(e) => setFilter(e.target.value)}>
                        <option value="ALL">All Providers</option>
                        <option value="PENDING">Pending</option>
                        <option value="APPROVED">Approved</option>
                        <option value="REJECTED">Rejected</option>
                    </select>
                </div>

                {filteredProviders.length === 0 && (
                    <p className="empty-text">No providers found.</p>
                )}

                {filteredProviders.map(provider => (
                    <div key={provider.id} className="provider-card">
                        <h3>{provider.providerName}</h3>
                        <span className={`status-badge status-${provider.verificationStatus}`}>
                            {provider.verificationStatus}
                        </span>
                        <p>📧 {provider.email}</p>
                        <p>📞 {provider.phone}</p>
                        <p>🔧 {provider.categoryName}</p>
                        <p>📍 {provider.area}, {provider.city}</p>
                        <p>💼 {provider.experienceYears} years experience</p>
                        <p>💰 ₹{provider.hourlyRate}/hour</p>
                        <p>⭐ Rating: {provider.averageRating > 0
                            ? provider.averageRating.toFixed(1)
                            : 'No ratings'}
                        </p>

                        {provider.verificationStatus === 'PENDING' && (
                            <div className="card-actions">
                                <button
                                    className="approve-btn"
                                    onClick={() => handleApprove(provider.id)}>
                                    Approve
                                </button>
                                <button
                                    className="reject-btn"
                                    onClick={() => setShowRejectForm(provider.id)}>
                                    Reject
                                </button>
                            </div>
                        )}

                        {showRejectForm === provider.id && (
                            <div className="inline-form">
                                <input
                                    type="text"
                                    placeholder="Enter rejection reason"
                                    value={rejectReason}
                                    onChange={(e) => setRejectReason(e.target.value)}
                                />
                                <button
                                    className="reject-btn"
                                    onClick={() => handleReject(provider.id)}>
                                    Confirm Reject
                                </button>
                                <button
                                    className="approve-btn"
                                    onClick={() => setShowRejectForm(null)}>
                                    Cancel
                                </button>
                            </div>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
};

export default ManageProviders;