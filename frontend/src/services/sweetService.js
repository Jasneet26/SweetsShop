import api from './api';

/**
 * Sweet Service
 * API calls for sweet/product management
 */
const sweetService = {
  /**
   * Get all sweets
   */
  getAllSweets: async () => {
    const response = await api.get('/sweets');
    return response.data;
  },

  /**
   * Get available sweets only
   */
  getAvailableSweets: async () => {
    const response = await api.get('/sweets/available');
    return response.data;
  },

  /**
   * Get sweet by ID
   * @param {number} id - Sweet ID
   */
  getSweetById: async (id) => {
    const response = await api.get(`/sweets/${id}`);
    return response.data;
  },

  /**
   * Search sweets with filters
   * @param {Object} filters - { name, category, minPrice, maxPrice }
   */
  searchSweets: async (filters) => {
    const params = new URLSearchParams();
    if (filters.name) params.append('name', filters.name);
    if (filters.category) params.append('category', filters.category);
    if (filters.minPrice) params.append('minPrice', filters.minPrice);
    if (filters.maxPrice) params.append('maxPrice', filters.maxPrice);
    
    const response = await api.get(`/sweets/search?${params.toString()}`);
    return response.data;
  },

  /**
   * Get all categories
   */
  getCategories: async () => {
    const response = await api.get('/categories');
    return response.data;
  },

  /**
   * Create a new sweet (Admin only)
   * @param {Object} sweetData - Sweet details
   */
  createSweet: async (sweetData) => {
    const response = await api.post('/sweets', sweetData);
    return response.data;
  },

  /**
   * Update sweet (Admin only)
   * @param {number} id - Sweet ID
   * @param {Object} sweetData - Updated details
   */
  updateSweet: async (id, sweetData) => {
    const response = await api.put(`/sweets/${id}`, sweetData);
    return response.data;
  },

  /**
   * Delete sweet (Admin only)
   * @param {number} id - Sweet ID
   */
  deleteSweet: async (id) => {
    const response = await api.delete(`/sweets/${id}`);
    return response.data;
  },

  /**
   * Restock sweet (Admin only)
   * @param {number} id - Sweet ID
   * @param {number} quantity - Quantity to add
   */
  restockSweet: async (id, quantity) => {
    const response = await api.patch(`/sweets/${id}/restock`, { quantity });
    return response.data;
  },
};

export default sweetService;
