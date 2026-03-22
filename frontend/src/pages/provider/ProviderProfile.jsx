import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Provider.css';

const ProviderProfile = () => {
    const [categories, setCategories] = useState([]);
    const [profile, setProfile] = useState(null);
    const [formData, setFormData] = useState({
        categoryId: '',
        experienceYears: '',
        hourlyRate: '',
        description: '',
        city: '',
        area: '',
        pincode: '',
        documentUrl: ''
    });
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');
    const [loading, setLoading] = useState(true);
    const [isEditing, setIsEditing] = useState(false);

    const navigate = useNavigate();

    useEffect(() => {
        fetchCategories();
        fetchProfile();
    }, []);

    const fetchCategories = async () => {
        try {
            const response = await api.get('/api/provider/categories');
            setCategories(response.data.data);
        } catch (err) {
            console.error('Failed to load categories');
        }
    };

    const fetchProfile = async () => {
        try {
            const response = await api.get('/api/provider/profile');
            setProfile(response.data.data);
            const p = response.data.data;
            setFormData({
                categoryId: p.categoryId || '',
                experienceYears: p.experienceYears || '',
                hourlyRate: p.hourlyRate || '',
                description: p.description || '',
                city: p.city || '',
                area: p.area || '',
                pincode: p.pincode || '',
                documentUrl: p.documentUrl || ''
            });
        } catch (err) {
            // Profile doesn't exist yet
            setIsEditing(true);
        } finally {
            setLoading(false);
        }
    };

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setSuccess('');

        try {
            if (profile) {
                await api.put('/api/provider/profile', formData);
                setSuccess('Profile updated successfully');
            } else {
                await api.post('/api/provider/profile', formData);
                setSuccess('Profile created successfully');
            }
            setIsEditing(false);
            fetchProfile();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to save profile');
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
                        onClick={() => navigate('/provider/bookings')}>
                        My Jobs
                    </button>
                </div>
            </nav>

            <div className="profile-container">
                <h2>My Profile</h2>

                {success && <div className="success-message">{success}</div>}
                {error && <div className="error-message">{error}</div>}

                {/* View Profile */}
                {profile && !isEditing && (
                    <div className="profile-form">
                        <div className="profile-view">
                            <p><strong>Service:</strong> {profile.categoryName}</p>
                            <p><strong>Experience:</strong> {profile.experienceYears} years</p>
                            <p><strong>Hourly Rate:</strong> ₹{profile.hourlyRate}</p>
                            <p><strong>Description:</strong> {profile.description}</p>
                            <p><strong>City:</strong> {profile.city}</p>
                            <p><strong>Area:</strong> {profile.area}</p>
                            <p><strong>Pincode:</strong> {profile.pincode}</p>
                            <p><strong>Rating:</strong> ⭐ {profile.averageRating > 0
                                ? profile.averageRating.toFixed(1)
                                : 'No ratings yet'}
                            </p>
                            <p><strong>Status:</strong>
                                <span className={`status-badge status-${profile.verificationStatus}`}>
                                    {profile.verificationStatus}
                                </span>
                            </p>
                        </div>
                        <button
                            className="submit-btn"
                            onClick={() => setIsEditing(true)}>
                            Edit Profile
                        </button>
                    </div>
                )}

                {/* Edit/Create Profile Form */}
                {isEditing && (
                    <div className="profile-form">
                        <form onSubmit={handleSubmit}>
                            <div className="form-group">
                                <label>Service Category</label>
                                <select
                                    name="categoryId"
                                    value={formData.categoryId}
                                    onChange={handleChange}
                                    required>
                                    <option value="">Select Category</option>
                                    {categories.map(cat => (
                                        <option key={cat.id} value={cat.id}>
                                            {cat.name}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="form-group">
                                <label>Experience Years</label>
                                <input
                                    type="number"
                                    name="experienceYears"
                                    placeholder="Years of experience"
                                    value={formData.experienceYears}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label>Hourly Rate (₹)</label>
                                <input
                                    type="number"
                                    name="hourlyRate"
                                    placeholder="Rate per hour"
                                    value={formData.hourlyRate}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label>Description</label>
                                <textarea
                                    name="description"
                                    placeholder="Describe your services"
                                    value={formData.description}
                                    onChange={handleChange}
                                    rows={3}
                                />
                            </div>

                            <div className="form-group">
                                <label>City</label>
                                <input
                                    type="text"
                                    name="city"
                                    placeholder="Your city"
                                    value={formData.city}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label>Area</label>
                                <input
                                    type="text"
                                    name="area"
                                    placeholder="Your area/locality"
                                    value={formData.area}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label>Pincode</label>
                                <input
                                    type="text"
                                    name="pincode"
                                    placeholder="Your pincode"
                                    value={formData.pincode}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            <div className="form-group">
                                <label>Document URL</label>
                                <input
                                    type="text"
                                    name="documentUrl"
                                    placeholder="Link to your document"
                                    value={formData.documentUrl}
                                    onChange={handleChange}
                                />
                            </div>

                            <button
                                type="submit"
                                className="submit-btn">
                                {profile ? 'Update Profile' : 'Create Profile'}
                            </button>

                            {profile && (
                                <button
                                    type="button"
                                    className="submit-btn"
                                    style={{ backgroundColor: '#666', marginTop: '8px' }}
                                    onClick={() => setIsEditing(false)}>
                                    Cancel
                                </button>
                            )}
                        </form>
                    </div>
                )}
            </div>
        </div>
    );
};

export default ProviderProfile;