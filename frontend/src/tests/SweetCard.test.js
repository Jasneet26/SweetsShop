import React from 'react';
import { render, screen, fireEvent } from './test-utils';
import SweetCard from '../components/sweet/SweetCard';

describe('SweetCard Component', () => {
  const mockSweet = {
    id: 1,
    name: 'Chocolate Truffle',
    category: 'Chocolate',
    price: 5.99,
    quantity: 50,
    description: 'Rich dark chocolate truffle',
    imageUrl: 'https://example.com/truffle.jpg',
    canPurchase: true,
  };

  const mockOnPurchase = jest.fn();

  beforeEach(() => {
    mockOnPurchase.mockClear();
  });

  it('renders sweet information correctly', () => {
    render(<SweetCard sweet={mockSweet} onPurchase={mockOnPurchase} />);

    expect(screen.getByText('Chocolate Truffle')).toBeInTheDocument();
    expect(screen.getByText('Chocolate')).toBeInTheDocument();
    expect(screen.getByText('$5.99')).toBeInTheDocument();
  });

  it('displays "In Stock" when quantity is available', () => {
    render(<SweetCard sweet={mockSweet} onPurchase={mockOnPurchase} />);

    expect(screen.getByText('In Stock')).toBeInTheDocument();
  });

  it('displays "Out of Stock" when quantity is zero', () => {
    const outOfStockSweet = { ...mockSweet, quantity: 0, canPurchase: false };
    render(<SweetCard sweet={outOfStockSweet} onPurchase={mockOnPurchase} />);

    expect(screen.getByText('Out of Stock')).toBeInTheDocument();
  });

  it('displays "Low Stock" when quantity is less than 10', () => {
    const lowStockSweet = { ...mockSweet, quantity: 5 };
    render(<SweetCard sweet={lowStockSweet} onPurchase={mockOnPurchase} />);

    expect(screen.getByText('Low Stock (5)')).toBeInTheDocument();
  });

  it('calls onPurchase when buy button is clicked', () => {
    render(<SweetCard sweet={mockSweet} onPurchase={mockOnPurchase} />);

    const buyButton = screen.getByText('Buy Now');
    fireEvent.click(buyButton);

    expect(mockOnPurchase).toHaveBeenCalledWith(mockSweet);
  });

  it('disables buy button when canPurchase is false', () => {
    const unavailableSweet = { ...mockSweet, canPurchase: false };
    render(<SweetCard sweet={unavailableSweet} onPurchase={mockOnPurchase} />);

    const buyButton = screen.getByText('Unavailable');
    expect(buyButton).toBeDisabled();
  });
});
