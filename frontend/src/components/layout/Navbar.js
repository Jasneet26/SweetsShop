import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './Navbar.css';

/**
 * Navigation Bar Component
 * Shows different options based on authentication status and role
 */
const Navbar = () => {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        {/* Logo */}
        <Link to="/" className="navbar-logo">
          <span className="logo-icon">🍬</span>
          <span className="logo-text">SweetsShop</span>
        </Link>

        {/* Navigation Links */}
        <div className="navbar-links">
          {user ? (
            <>
              <Link to="/dashboard" className="nav-link">
                Shop
              </Link>
              <Link to="/purchases" className="nav-link">
                My Orders
              </Link>
              <Link to="/help" className="nav-link help-link">
                Help & Support
              </Link>
              {isAdmin() && (
                <Link to="/admin" className="nav-link admin-link">
                  Admin Panel
                </Link>
              )}
              <div className="navbar-user">
                <span className="user-greeting">
                  Hello, {user.fullName || user.username}!
                </span>
                <span className={`user-role ${user.role.toLowerCase()}`}>
                  {user.role}
                </span>
                <button onClick={handleLogout} className="btn-logout">
                  Logout
                </button>
              </div>
            </>
          ) : (
            <>
              <Link to="/login" className="nav-link">
                Login
              </Link>
              <Link to="/register" className="btn btn-primary nav-btn">
                Sign Up
              </Link>
            </>
          )}
        </div>

        {/* Mobile Menu Button */}
        <button className="navbar-mobile-toggle" aria-label="Toggle menu">
          <span></span>
          <span></span>
          <span></span>
        </button>
      </div>
    </nav>
  );
};

export default Navbar;
