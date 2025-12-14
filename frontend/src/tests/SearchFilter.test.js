import React from 'react';
import { render, screen, fireEvent } from './test-utils';
import SearchFilter from '../components/sweet/SearchFilter';

describe('SearchFilter Component', () => {
  const mockCategories = ['Chocolate', 'Candy', 'Cookies', 'Cakes'];
  const mockOnSearch = jest.fn();
  const mockOnFilterChange = jest.fn();

  beforeEach(() => {
    mockOnSearch.mockClear();
    mockOnFilterChange.mockClear();
  });

  it('renders search input', () => {
    render(
      <SearchFilter
        categories={mockCategories}
        onSearch={mockOnSearch}
        onFilterChange={mockOnFilterChange}
      />
    );

    expect(screen.getByPlaceholderText('Search sweets...')).toBeInTheDocument();
  });

  it('renders category select with all options', () => {
    render(
      <SearchFilter
        categories={mockCategories}
        onSearch={mockOnSearch}
        onFilterChange={mockOnFilterChange}
      />
    );

    expect(screen.getByText('All Categories')).toBeInTheDocument();
    expect(screen.getByRole('combobox')).toBeInTheDocument();
  });

  it('calls onSearch when typing in search input', () => {
    render(
      <SearchFilter
        categories={mockCategories}
        onSearch={mockOnSearch}
        onFilterChange={mockOnFilterChange}
      />
    );

    const searchInput = screen.getByPlaceholderText('Search sweets...');
    fireEvent.change(searchInput, { target: { value: 'chocolate' } });

    expect(mockOnSearch).toHaveBeenCalledWith('chocolate');
  });

  it('calls onFilterChange when selecting a category', () => {
    render(
      <SearchFilter
        categories={mockCategories}
        onSearch={mockOnSearch}
        onFilterChange={mockOnFilterChange}
      />
    );

    const categorySelect = screen.getByRole('combobox');
    fireEvent.change(categorySelect, { target: { value: 'Chocolate' } });

    expect(mockOnFilterChange).toHaveBeenCalledWith(
      expect.objectContaining({ category: 'Chocolate' })
    );
  });

  it('renders price filter inputs', () => {
    render(
      <SearchFilter
        categories={mockCategories}
        onSearch={mockOnSearch}
        onFilterChange={mockOnFilterChange}
      />
    );

    expect(screen.getByPlaceholderText('Min')).toBeInTheDocument();
    expect(screen.getByPlaceholderText('Max')).toBeInTheDocument();
  });

  it('clears all filters when clear button is clicked', () => {
    render(
      <SearchFilter
        categories={mockCategories}
        onSearch={mockOnSearch}
        onFilterChange={mockOnFilterChange}
      />
    );

    // First set some values
    const searchInput = screen.getByPlaceholderText('Search sweets...');
    fireEvent.change(searchInput, { target: { value: 'test' } });

    // Click clear button
    const clearButton = screen.getByText('Clear');
    fireEvent.click(clearButton);

    expect(searchInput.value).toBe('');
  });
});
