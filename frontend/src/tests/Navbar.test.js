import React from 'react';
import { render, screen } from './test-utils';
import Navbar from '../components/common/Navbar';
import { useAuth } from '../context/AuthContext';

// Mock useAuth hook
jest.mock('../context/AuthContext', () => ({
  useAuth: jest.fn(),
  AuthProvider: ({ children }) => <div>{children}</div>,
}));

describe('Navbar Component', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('renders brand logo', () => {
    useAuth.mockReturnValue({
      user: null,
      isAuthenticated: () => false,
      logout: jest.fn(),
    });

    render(<Navbar />);
    expect(screen.getByText(/Sweet Shop/)).toBeInTheDocument();
  });

  it('shows login and register links when not authenticated', () => {
    useAuth.mockReturnValue({
      user: null,
      isAuthenticated: () => false,
      logout: jest.fn(),
    });

    render(<Navbar />);
    expect(screen.getByText('Login')).toBeInTheDocument();
    expect(screen.getByText('Register')).toBeInTheDocument();
  });

  it('shows shop and logout links when authenticated', () => {
    useAuth.mockReturnValue({
      user: { username: 'testuser', role: 'USER' },
      isAuthenticated: () => true,
      isAdmin: () => false,
      logout: jest.fn(),
    });

    render(<Navbar />);
    expect(screen.getByText('Shop')).toBeInTheDocument();
    expect(screen.getByText('Logout')).toBeInTheDocument();
    expect(screen.queryByText('Login')).not.toBeInTheDocument();
  });

  it('shows admin panel link for admin users', () => {
    useAuth.mockReturnValue({
      user: { username: 'admin', role: 'ADMIN' },
      isAuthenticated: () => true,
      isAdmin: () => true,
      logout: jest.fn(),
    });

    render(<Navbar />);
    expect(screen.getByText('Admin')).toBeInTheDocument();
  });

  it('does not show admin panel link for regular users', () => {
    useAuth.mockReturnValue({
      user: { username: 'user', role: 'USER' },
      isAuthenticated: () => true,
      isAdmin: () => false,
      logout: jest.fn(),
    });

    render(<Navbar />);
    expect(screen.queryByText('Admin')).not.toBeInTheDocument();
  });
});
