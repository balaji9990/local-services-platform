import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './Customer.css';

const Home = () => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    return (
        <div className="home-container">
            <nav className="navbar">
                <h1 className="nav-brand">Local Services</h1>
                <div className="nav-links">
                    <span className="nav-user">Hi, {user?.name}</span>
                    <button
                        className="nav-btn"
                        onClick={() => navigate('/search')}>
                        Find Services
                    </button>
                    <button
                        className="nav-btn"
                        onClick={() => navigate('/my-bookings')}>
                        My Bookings
                    </button>
                    <button
                        className="nav-btn logout"
                        onClick={logout}>
                        Logout
                    </button>
                </div>
            </nav>

            <div className="hero-section">
                <h2>Find Trusted Local Services</h2>
                <p>Book verified plumbers, electricians and more near you</p>
                <button
                    className="hero-btn"
                    onClick={() => navigate('/search')}>
                    Search Now
                </button>
            </div>

            <div className="services-section">
                <h3>Our Services</h3>
                <div className="services-grid">
                    <div className="service-card"
                        onClick={() => navigate('/search')}>
                        <div className="service-icon">🔧</div>
                        <h4>Plumber</h4>
                        <p>Fix leaks, pipes and more</p>
                    </div>
                    <div className="service-card"
                        onClick={() => navigate('/search')}>
                        <div className="service-icon">⚡</div>
                        <h4>Electrician</h4>
                        <p>Wiring, repairs and installations</p>
                    </div>
                    <div className="service-card"
                        onClick={() => navigate('/search')}>
                        <div className="service-icon">🏠</div>
                        <h4>More Services</h4>
                        <p>Coming soon</p>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Home;