import api from './api';

/**
 * Purchase Service
 * API calls for purchase operations
 */
const purchaseService = {
  /**
   * Make a purchase
   * @param {number} sweetId - ID of the sweet to purchase
   * @param {number} quantity - Quantity to purchase
   */
  purchaseSweet: async (sweetId, quantity) => {
    const response = await api.post('/purchases', { sweetId, quantity });
    return response.data;
  },

  /**
   * Get user's purchase history
   */
  getPurchaseHistory: async () => {
    const response = await api.get('/purchases');
    return response.data;
  },

  /**
   * Get all purchases (Admin only)
   */
  getAllPurchases: async () => {
    const response = await api.get('/purchases/all');
    return response.data;
  },

  /**
   * Get purchase by ID
   * @param {number} id - Purchase ID
   */
  getPurchaseById: async (id) => {
    const response = await api.get(`/purchases/${id}`);
    return response.data;
  },
};

export default purchaseService;
