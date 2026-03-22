import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import './Customer.css';

const SearchProviders = () => {
    const [categories, setCategories] = useState([]);
    const [categoryId, setCategoryId] = useState('');
    const [city, setCity] = useState('');
    const [providers, setProviders] = useState([]);
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const [showBookingForm, setShowBookingForm] = useState(false);
    const [selectedProvider, setSelectedProvider] = useState(null);
    const [bookingData, setBookingData] = useState({
        title: '',
        description: '',
        address: '',
        scheduledTime: ''
    });
    const [bookingSuccess, setBookingSuccess] = useState('');

    const navigate = useNavigate();

    // Load categories on mount
    useEffect(() => {
        const fetchCategories = async () => {
            try {
                const response = await api.get('/api/provider/categories');
                setCategories(response.data.data);
            } catch (err) {
                console.error('Failed to load categories');
            }
        };
        fetchCategories();
    }, []);

    const handleSearch = async (e) => {
        e.preventDefault();
        setError('');
        setLoading(true);

        try {
            const response = await api.get(
                `/api/provider/search?categoryId=${categoryId}&city=${city}`
            );
            setProviders(response.data.data);
        } catch (err) {
            setError('No providers found');
        } finally {
            setLoading(false);
        }
    };

    const handleBookNow = (provider) => {
        setSelectedProvider(provider);
        setShowBookingForm(true);
    };

   const handleBookingSubmit = async (e) => {
    e.preventDefault();
    setError('');

    try {
        await api.post('/api/bookings', {
            providerId: selectedProvider.id,
            categoryId: selectedProvider.categoryId,
            title: bookingData.title,
            description: bookingData.description,
            address: bookingData.address,
            city: city,
            scheduledTime: bookingData.scheduledTime + ':00' // ← add seconds
        });

        setBookingSuccess('Booking created successfully');
        setShowBookingForm(false);
        setTimeout(() => {
            setBookingSuccess('');
            navigate('/my-bookings');
        }, 2000);

    } catch (err) {
        setError(err.response?.data?.message || 'Booking failed');
    }
};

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
                        onClick={() => navigate('/my-bookings')}>
                        My Bookings
                    </button>
                </div>
            </nav>

            <div className="search-container">
                <h2>Find Service Providers</h2>

                {bookingSuccess &&
                    <div className="success-message">{bookingSuccess}</div>}
                {error &&
                    <div className="error-message">{error}</div>}

                <form className="search-form" onSubmit={handleSearch}>
                    <select
                        value={categoryId}
                        onChange={(e) => setCategoryId(e.target.value)}
                        required>
                        <option value="">Select Service</option>
                        {categories.map(cat => (
                            <option key={cat.id} value={cat.id}>
                                {cat.name}
                            </option>
                        ))}
                    </select>

                    <input
                        type="text"
                        placeholder="Enter your city"
                        value={city}
                        onChange={(e) => setCity(e.target.value)}
                        required
                    />

                    <button
                        type="submit"
                        className="search-btn"
                        disabled={loading}>
                        {loading ? 'Searching...' : 'Search'}
                    </button>
                </form>

                {/* Provider Results */}
                <div className="providers-grid">
                    {providers.map(provider => (
                        <div key={provider.id} className="provider-card">
                            <h3>{provider.providerName}</h3>
                            <p>📞 {provider.phone}</p>
                            <p>🔧 {provider.categoryName}</p>
                            <p>📍 {provider.area}, {provider.city}</p>
                            <p>💼 {provider.experienceYears} years experience</p>
                            <p>💰 ₹{provider.hourlyRate}/hour</p>
                            <p className="provider-rating">
                                ⭐ {provider.averageRating > 0
                                    ? provider.averageRating.toFixed(1)
                                    : 'No ratings yet'}
                            </p>
                            <p>{provider.description}</p>
                            <button
                                className="book-btn"
                                onClick={() => handleBookNow(provider)}>
                                Book Now
                            </button>
                        </div>
                    ))}
                </div>

                {/* Booking Form Modal */}
                {showBookingForm && (
                    <div className="modal-overlay">
                        <div className="modal-box">
                            <h3>Book {selectedProvider?.providerName}</h3>
                            <p>Rate: ₹{selectedProvider?.hourlyRate}/hour</p>

                            <form onSubmit={handleBookingSubmit}>
                                <div className="form-group">
                                    <label>Service Title</label>
                                    <input
                                        type="text"
                                        placeholder="e.g. Fix leaking pipe"
                                        value={bookingData.title}
                                        onChange={(e) => setBookingData({
                                            ...bookingData,
                                            title: e.target.value
                                        })}
                                        required
                                    />
                                </div>

                                <div className="form-group">
                                    <label>Description</label>
                                    <input
                                        type="text"
                                        placeholder="Describe the problem"
                                        value={bookingData.description}
                                        onChange={(e) => setBookingData({
                                            ...bookingData,
                                            description: e.target.value
                                        })}
                                        required
                                    />
                                </div>

                                <div className="form-group">
                                    <label>Address</label>
                                    <input
                                        type="text"
                                        placeholder="Enter your address"
                                        value={bookingData.address}
                                        onChange={(e) => setBookingData({
                                            ...bookingData,
                                            address: e.target.value
                                        })}
                                        required
                                    />
                                </div>

                                <div className="form-group">
                                    <label>Scheduled Time</label>
                                    <input
                                        type="datetime-local"
                                        value={bookingData.scheduledTime}
                                        onChange={(e) => setBookingData({
                                            ...bookingData,
                                            scheduledTime: e.target.value
                                        })}
                                        required
                                    />
                                </div>

                                <div className="modal-actions">
                                    <button
                                        type="submit"
                                        className="auth-btn">
                                        Confirm Booking
                                    </button>
                                    <button
                                        type="button"
                                        className="cancel-modal-btn"
                                        onClick={() => setShowBookingForm(false)}>
                                        Cancel
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
};

export default SearchProviders;