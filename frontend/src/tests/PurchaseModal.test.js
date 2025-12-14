import React from 'react';
import { render, screen, fireEvent, waitFor } from './test-utils';
import PurchaseModal from '../components/sweet/PurchaseModal';
import purchaseService from '../services/purchaseService';

// Mock the purchase service
jest.mock('../services/purchaseService');

describe('PurchaseModal Component', () => {
  const mockSweet = {
    id: 1,
    name: 'Chocolate Truffle',
    price: 5.99,
    quantity: 50,
    imageUrl: 'https://example.com/truffle.jpg',
  };

  const mockOnClose = jest.fn();
  const mockOnPurchaseComplete = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('renders sweet information correctly', () => {
    render(
      <PurchaseModal
        sweet={mockSweet}
        onClose={mockOnClose}
        onPurchaseComplete={mockOnPurchaseComplete}
      />
    );

    expect(screen.getByText('Purchase Chocolate Truffle')).toBeInTheDocument();
    expect(screen.getByText('$5.99 each')).toBeInTheDocument();
  });

  it('updates total price when quantity changes', () => {
    render(
      <PurchaseModal
        sweet={mockSweet}
        onClose={mockOnClose}
        onPurchaseComplete={mockOnPurchaseComplete}
      />
    );

    const increaseButton = screen.getByText('+');
    fireEvent.click(increaseButton);
    fireEvent.click(increaseButton);

    // Quantity should be 3, total should be 3 * 5.99 = 17.97
    expect(screen.getByText('$17.97')).toBeInTheDocument();
  });

  it('does not allow quantity below 1', () => {
    render(
      <PurchaseModal
        sweet={mockSweet}
        onClose={mockOnClose}
        onPurchaseComplete={mockOnPurchaseComplete}
      />
    );

    const decreaseButton = screen.getByText('-');
    fireEvent.click(decreaseButton);
    fireEvent.click(decreaseButton);

    // Quantity should still be 1
    expect(screen.getByDisplayValue('1')).toBeInTheDocument();
  });

  it('does not allow quantity above available stock', () => {
    const limitedSweet = { ...mockSweet, quantity: 3 };
    render(
      <PurchaseModal
        sweet={limitedSweet}
        onClose={mockOnClose}
        onPurchaseComplete={mockOnPurchaseComplete}
      />
    );

    const increaseButton = screen.getByText('+');
    fireEvent.click(increaseButton);
    fireEvent.click(increaseButton);
    fireEvent.click(increaseButton);
    fireEvent.click(increaseButton);

    // Quantity should be capped at 3
    expect(screen.getByDisplayValue('3')).toBeInTheDocument();
  });

  it('calls onClose when close button is clicked', () => {
    render(
      <PurchaseModal
        sweet={mockSweet}
        onClose={mockOnClose}
        onPurchaseComplete={mockOnPurchaseComplete}
      />
    );

    const closeButton = screen.getByText('×');
    fireEvent.click(closeButton);

    expect(mockOnClose).toHaveBeenCalled();
  });

  it('submits purchase successfully', async () => {
    purchaseService.makePurchase.mockResolvedValueOnce({
      success: true,
      data: { id: 1, totalPrice: 5.99 },
    });

    render(
      <PurchaseModal
        sweet={mockSweet}
        onClose={mockOnClose}
        onPurchaseComplete={mockOnPurchaseComplete}
      />
    );

    const confirmButton = screen.getByText('Confirm Purchase');
    fireEvent.click(confirmButton);

    await waitFor(() => {
      expect(purchaseService.makePurchase).toHaveBeenCalledWith(1, 1);
    });

    await waitFor(() => {
      expect(mockOnPurchaseComplete).toHaveBeenCalled();
    });
  });
});
