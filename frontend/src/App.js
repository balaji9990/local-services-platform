import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './routes/ProtectedRoute';

import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import SendOtp from './pages/auth/SendOtp';
import VerifyOtp from './pages/auth/VerifyOtp';
import ForgotPassword from './pages/auth/ForgotPassword';

import Home from './pages/customer/Home';
import SearchProviders from './pages/customer/SearchProviders';
import MyBookings from './pages/customer/MyBookings';

import ProviderDashboard from './pages/provider/ProviderDashboard';
import ProviderProfile from './pages/provider/ProviderProfile';
import ProviderBookings from './pages/provider/ProviderBookings';

import AdminDashboard from './pages/admin/AdminDashboard';
import ManageProviders from './pages/admin/ManageProviders';
import ManageBookings from './pages/admin/ManageBookings';
import PlatformEarnings from './pages/admin/PlatformEarnings';

function App() {
    return (
        <AuthProvider>
            <Router>
                <Routes>
                    <Route path="/" element={<Navigate to="/login" />} />
                    <Route path="/login" element={<Login />} />
                    <Route path="/register" element={<Register />} />
                    <Route path="/send-otp" element={<SendOtp />} />
                    <Route path="/verify-otp" element={<VerifyOtp />} />
                    <Route path="/forgot-password" element={<ForgotPassword />} />

                    <Route path="/home" element={
                        <ProtectedRoute allowedRoles={['CUSTOMER']}>
                            <Home />
                        </ProtectedRoute>
                    } />
                    <Route path="/search" element={
                        <ProtectedRoute allowedRoles={['CUSTOMER']}>
                            <SearchProviders />
                        </ProtectedRoute>
                    } />
                    <Route path="/my-bookings" element={
                        <ProtectedRoute allowedRoles={['CUSTOMER']}>
                            <MyBookings />
                        </ProtectedRoute>
                    } />

                    <Route path="/provider/dashboard" element={
                        <ProtectedRoute allowedRoles={['PROVIDER']}>
                            <ProviderDashboard />
                        </ProtectedRoute>
                    } />
                    <Route path="/provider/profile" element={
                        <ProtectedRoute allowedRoles={['PROVIDER']}>
                            <ProviderProfile />
                        </ProtectedRoute>
                    } />
                    <Route path="/provider/bookings" element={
                        <ProtectedRoute allowedRoles={['PROVIDER']}>
                            <ProviderBookings />
                        </ProtectedRoute>
                    } />

                    <Route path="/admin/dashboard" element={
                        <ProtectedRoute allowedRoles={['ADMIN']}>
                            <AdminDashboard />
                        </ProtectedRoute>
                    } />
                    <Route path="/admin/providers" element={
                        <ProtectedRoute allowedRoles={['ADMIN']}>
                            <ManageProviders />
                        </ProtectedRoute>
                    } />
                    <Route path="/admin/bookings" element={
                        <ProtectedRoute allowedRoles={['ADMIN']}>
                            <ManageBookings />
                        </ProtectedRoute>
                    } />
                    <Route path="/admin/earnings" element={
                        <ProtectedRoute allowedRoles={['ADMIN']}>
                            <PlatformEarnings />
                        </ProtectedRoute>
                    } />

                    <Route path="/unauthorized" element={
                        <div style={{
                            display: 'flex',
                            justifyContent: 'center',
                            alignItems: 'center',
                            height: '100vh'
                        }}>
                            <h1 style={{ color: 'red' }}>Unauthorized Access</h1>
                        </div>
                    } />
                </Routes>
            </Router>
        </AuthProvider>
    );
}

export default App;