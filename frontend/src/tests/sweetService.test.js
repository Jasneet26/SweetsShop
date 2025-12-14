import sweetService from '../services/sweetService';
import api from '../services/api';

// Mock the api module
jest.mock('../services/api');

describe('SweetService', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('getAllSweets', () => {
    it('fetches all sweets from API', async () => {
      const mockSweets = [
        { id: 1, name: 'Chocolate', price: 5.99 },
        { id: 2, name: 'Candy', price: 2.99 },
      ];
      api.get.mockResolvedValueOnce({
        data: { success: true, data: mockSweets },
      });

      const result = await sweetService.getAllSweets();

      expect(api.get).toHaveBeenCalledWith('/sweets');
      expect(result.data).toEqual(mockSweets);
    });
  });

  describe('getSweetById', () => {
    it('fetches single sweet by ID', async () => {
      const mockSweet = { id: 1, name: 'Chocolate', price: 5.99 };
      api.get.mockResolvedValueOnce({
        data: { success: true, data: mockSweet },
      });

      const result = await sweetService.getSweetById(1);

      expect(api.get).toHaveBeenCalledWith('/sweets/1');
      expect(result.data).toEqual(mockSweet);
    });
  });

  describe('createSweet', () => {
    it('sends POST request with sweet data', async () => {
      const sweetData = {
        name: 'New Sweet',
        category: 'Candy',
        price: 3.99,
        quantity: 100,
      };
      api.post.mockResolvedValueOnce({
        data: { success: true, data: { id: 3, ...sweetData } },
      });

      await sweetService.createSweet(sweetData);

      expect(api.post).toHaveBeenCalledWith('/sweets', sweetData);
    });
  });

  describe('updateSweet', () => {
    it('sends PUT request with updated data', async () => {
      const updateData = { name: 'Updated Sweet', price: 4.99 };
      api.put.mockResolvedValueOnce({
        data: { success: true, data: { id: 1, ...updateData } },
      });

      await sweetService.updateSweet(1, updateData);

      expect(api.put).toHaveBeenCalledWith('/sweets/1', updateData);
    });
  });

  describe('deleteSweet', () => {
    it('sends DELETE request for sweet', async () => {
      api.delete.mockResolvedValueOnce({
        data: { success: true },
      });

      await sweetService.deleteSweet(1);

      expect(api.delete).toHaveBeenCalledWith('/sweets/1');
    });
  });

  describe('searchSweets', () => {
    it('searches sweets with query parameter', async () => {
      const mockResults = [{ id: 1, name: 'Chocolate Bar' }];
      api.get.mockResolvedValueOnce({
        data: { success: true, data: mockResults },
      });

      const result = await sweetService.searchSweets('chocolate');

      expect(api.get).toHaveBeenCalledWith('/sweets/search?keyword=chocolate');
      expect(result.data).toEqual(mockResults);
    });
  });

  describe('getCategories', () => {
    it('fetches all categories', async () => {
      const mockCategories = ['Chocolate', 'Candy', 'Cookies'];
      api.get.mockResolvedValueOnce({
        data: { success: true, data: mockCategories },
      });

      const result = await sweetService.getCategories();

      expect(api.get).toHaveBeenCalledWith('/categories');
      expect(result.data).toEqual(mockCategories);
    });
  });

  describe('restockSweet', () => {
    it('sends restock request with quantity', async () => {
      api.patch.mockResolvedValueOnce({
        data: { success: true },
      });

      await sweetService.restockSweet(1, 50);

      expect(api.patch).toHaveBeenCalledWith('/sweets/1/restock', { quantity: 50 });
    });
  });
});
