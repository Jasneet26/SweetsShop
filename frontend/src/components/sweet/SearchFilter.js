import React, { useState } from 'react';
import './SearchFilter.css';

/**
 * Search and Filter Component
 * Allows users to search and filter sweets
 */
const SearchFilter = ({ categories, onSearch, onFilterChange }) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');

  const handleSearch = (e) => {
    const value = e.target.value;
    setSearchTerm(value);
    onSearch(value);
  };

  const handleCategoryChange = (e) => {
    const value = e.target.value;
    setSelectedCategory(value);
    onFilterChange({ category: value, minPrice, maxPrice });
  };

  const handlePriceChange = (type, value) => {
    if (type === 'min') {
      setMinPrice(value);
      onFilterChange({ category: selectedCategory, minPrice: value, maxPrice });
    } else {
      setMaxPrice(value);
      onFilterChange({ category: selectedCategory, minPrice, maxPrice: value });
    }
  };

  const handleReset = () => {
    setSearchTerm('');
    setSelectedCategory('');
    setMinPrice('');
    setMaxPrice('');
    onSearch('');
    onFilterChange({ category: '', minPrice: '', maxPrice: '' });
  };

  return (
    <div className="search-filter">
      {/* Search Input */}
      <div className="search-box">
        <span className="search-icon">🔍</span>
        <input
          type="text"
          placeholder="Search sweets..."
          value={searchTerm}
          onChange={handleSearch}
          className="search-input"
        />
      </div>

      {/* Filter Controls */}
      <div className="filter-controls">
        {/* Category Filter */}
        <div className="filter-group">
          <label className="filter-label">Category</label>
          <select
            value={selectedCategory}
            onChange={handleCategoryChange}
            className="filter-select"
          >
            <option value="">All Categories</option>
            {categories.map((category) => (
              <option key={category} value={category}>
                {category}
              </option>
            ))}
          </select>
        </div>

        {/* Price Range Filter */}
        <div className="filter-group">
          <label className="filter-label">Price Range</label>
          <div className="price-inputs">
            <input
              type="number"
              placeholder="Min"
              value={minPrice}
              onChange={(e) => handlePriceChange('min', e.target.value)}
              className="price-input"
              min="0"
              step="0.01"
            />
            <span className="price-separator">-</span>
            <input
              type="number"
              placeholder="Max"
              value={maxPrice}
              onChange={(e) => handlePriceChange('max', e.target.value)}
              className="price-input"
              min="0"
              step="0.01"
            />
          </div>
        </div>

        {/* Reset Button */}
        <button className="btn-reset" onClick={handleReset}>
          Reset Filters
        </button>
      </div>
    </div>
  );
};

export default SearchFilter;
