import { authService } from '../services/authService';
import api from '../services/api';

// Mock the api module
jest.mock('../services/api');

describe('AuthService', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorage.clear();
  });

  describe('login', () => {
    it('calls API with correct credentials', async () => {
      const mockResponse = {
        data: {
          success: true,
          data: {
            token: 'jwt-token',
            username: 'testuser',
            role: 'USER',
          },
        },
      };
      api.post.mockResolvedValueOnce(mockResponse);

      await authService.login('testuser', 'password');

      expect(api.post).toHaveBeenCalledWith('/auth/login', {
        username: 'testuser',
        password: 'password',
      });
    });

    it('stores token in localStorage on success', async () => {
      const mockResponse = {
        data: {
          success: true,
          data: {
            token: 'jwt-token',
            username: 'testuser',
            role: 'USER',
          },
        },
      };
      api.post.mockResolvedValueOnce(mockResponse);

      await authService.login('testuser', 'password');

      expect(localStorage.getItem('token')).toBe('jwt-token');
    });
  });

  describe('register', () => {
    it('calls API with correct user data', async () => {
      const userData = {
        username: 'newuser',
        email: 'new@example.com',
        password: 'password123',
        fullName: 'New User',
      };
      const mockResponse = {
        data: {
          success: true,
          data: {
            token: 'jwt-token',
            username: 'newuser',
            role: 'USER',
          },
        },
      };
      api.post.mockResolvedValueOnce(mockResponse);

      await authService.register(userData);

      expect(api.post).toHaveBeenCalledWith('/auth/register', userData);
    });
  });

  describe('logout', () => {
    it('removes token from localStorage', () => {
      localStorage.setItem('token', 'jwt-token');
      localStorage.setItem('user', JSON.stringify({ username: 'test' }));

      authService.logout();

      expect(localStorage.getItem('token')).toBeNull();
      expect(localStorage.getItem('user')).toBeNull();
    });
  });

  describe('isAuthenticated', () => {
    it('returns true when token exists', () => {
      localStorage.setItem('token', 'jwt-token');
      expect(authService.isAuthenticated()).toBe(true);
    });

    it('returns false when token does not exist', () => {
      expect(authService.isAuthenticated()).toBe(false);
    });
  });
});
