import { useState } from 'react';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import api from '../../api/axios';
import './Auth.css';

const VerifyOtp = () => {
    const [otp, setOtp] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const navigate = useNavigate();
    const location = useLocation();

    const email = location.state?.email;
    const type = location.state?.type;

    const handleVerify = async (e) => {
        e.preventDefault();
        setError('');
        setLoading(true);

        try {
            await api.post('/api/auth/verify-otp', {
                email,
                otp,
                otpType: type
            });

            if (type === 'REGISTRATION') {
                navigate('/register', { state: { email } });
            } else {
                navigate('/forgot-password', { state: { email, verified: true } });
            }

        } catch (err) {
            setError(err.response?.data?.message || 'Invalid OTP');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-box">
                <h2>Verify OTP</h2>
                <p className="auth-subtitle">
                    Enter the OTP sent to {email}
                </p>

                {error && <div className="error-message">{error}</div>}

                <form onSubmit={handleVerify}>
                    <div className="form-group">
                        <label>OTP</label>
                        <input
                            type="text"
                            placeholder="Enter 6 digit OTP"
                            value={otp}
                            onChange={(e) => setOtp(e.target.value)}
                            maxLength={6}
                            required
                        />
                    </div>

                    <button
                        type="submit"
                        className="auth-btn"
                        disabled={loading}>
                        {loading ? 'Verifying...' : 'Verify OTP'}
                    </button>
                </form>

                <div className="auth-links">
                    <Link to="/send-otp">Resend OTP</Link>
                    <span> | </span>
                    <Link to="/login">Back to Login</Link>
                </div>
            </div>
        </div>
    );
};

export default VerifyOtp;