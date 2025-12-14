import purchaseService from '../services/purchaseService';
import api from '../services/api';

// Mock the api module
jest.mock('../services/api');

describe('PurchaseService', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('makePurchase', () => {
    it('sends purchase request with correct data', async () => {
      const mockResponse = {
        data: {
          success: true,
          data: {
            id: 1,
            sweetName: 'Chocolate',
            quantity: 3,
            totalPrice: 17.97,
          },
        },
      };
      api.post.mockResolvedValueOnce(mockResponse);

      const result = await purchaseService.makePurchase(1, 3);

      expect(api.post).toHaveBeenCalledWith('/purchases', {
        sweetId: 1,
        quantity: 3,
      });
      expect(result.data.totalPrice).toBe(17.97);
    });

    it('handles insufficient stock error', async () => {
      api.post.mockRejectedValueOnce({
        response: {
          status: 400,
          data: { message: 'Insufficient stock' },
        },
      });

      await expect(purchaseService.makePurchase(1, 100)).rejects.toMatchObject({
        response: {
          status: 400,
          data: { message: 'Insufficient stock' },
        },
      });
    });
  });

  describe('getPurchaseHistory', () => {
    it('fetches user purchase history', async () => {
      const mockPurchases = [
        {
          id: 1,
          sweetName: 'Chocolate',
          quantity: 2,
          totalPrice: 11.98,
          purchasedAt: '2024-01-15T10:30:00',
        },
        {
          id: 2,
          sweetName: 'Candy',
          quantity: 5,
          totalPrice: 14.95,
          purchasedAt: '2024-01-14T15:45:00',
        },
      ];
      api.get.mockResolvedValueOnce({
        data: { success: true, data: mockPurchases },
      });

      const result = await purchaseService.getPurchaseHistory();

      expect(api.get).toHaveBeenCalledWith('/purchases/history');
      expect(result.data).toHaveLength(2);
    });
  });

  describe('getPurchaseById', () => {
    it('fetches single purchase by ID', async () => {
      const mockPurchase = {
        id: 1,
        sweetName: 'Chocolate',
        quantity: 2,
        totalPrice: 11.98,
      };
      api.get.mockResolvedValueOnce({
        data: { success: true, data: mockPurchase },
      });

      const result = await purchaseService.getPurchaseById(1);

      expect(api.get).toHaveBeenCalledWith('/purchases/1');
      expect(result.data.id).toBe(1);
    });
  });
});
