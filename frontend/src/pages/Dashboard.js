import React, { useState, useEffect, useCallback } from 'react';
import { toast } from 'react-toastify';
import sweetService from '../services/sweetService';
import SweetCard from '../components/sweet/SweetCard';
import SearchFilter from '../components/sweet/SearchFilter';
import PurchaseModal from '../components/sweet/PurchaseModal';
import Loading from '../components/common/Loading';
import './Dashboard.css';

/**
 * Dashboard Page - Main shopping page
 * Displays all sweets with search and filter functionality
 */
const Dashboard = () => {
  const [sweets, setSweets] = useState([]);
  const [filteredSweets, setFilteredSweets] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedSweet, setSelectedSweet] = useState(null);
  const [showPurchaseModal, setShowPurchaseModal] = useState(false);

  // Fetch sweets and categories on mount
  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const [sweetsResponse, categoriesResponse] = await Promise.all([
        sweetService.getAllSweets(),
        sweetService.getCategories(),
      ]);

      if (sweetsResponse.success) {
        setSweets(sweetsResponse.data);
        setFilteredSweets(sweetsResponse.data);
      }

      if (categoriesResponse.success) {
        setCategories(categoriesResponse.data);
      }
    } catch (error) {
      toast.error('Failed to load sweets');
      console.error('Error fetching data:', error);
    } finally {
      setLoading(false);
    }
  };

  // Search handler
  const handleSearch = useCallback((searchTerm) => {
    if (!searchTerm.trim()) {
      setFilteredSweets(sweets);
      return;
    }

    const filtered = sweets.filter((sweet) =>
      sweet.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      sweet.category.toLowerCase().includes(searchTerm.toLowerCase()) ||
      sweet.description?.toLowerCase().includes(searchTerm.toLowerCase())
    );
    setFilteredSweets(filtered);
  }, [sweets]);

  // Filter handler
  const handleFilterChange = useCallback(({ category, minPrice, maxPrice }) => {
    let filtered = [...sweets];

    if (category) {
      filtered = filtered.filter((sweet) =>
        sweet.category.toLowerCase() === category.toLowerCase()
      );
    }

    if (minPrice) {
      filtered = filtered.filter((sweet) =>
        sweet.price >= parseFloat(minPrice)
      );
    }

    if (maxPrice) {
      filtered = filtered.filter((sweet) =>
        sweet.price <= parseFloat(maxPrice)
      );
    }

    setFilteredSweets(filtered);
  }, [sweets]);

  // Purchase handler
  const handlePurchase = (sweet) => {
    setSelectedSweet(sweet);
    setShowPurchaseModal(true);
  };

  // Purchase complete handler
  const handlePurchaseComplete = () => {
    // Refresh sweets to update quantities
    fetchData();
  };

  if (loading) {
    return <Loading text="Loading sweets..." />;
  }

  return (
    <div className="dashboard">
      <div className="container">
        {/* Header */}
        <div className="dashboard-header">
          <h1>🍬 ApniMithai</h1>
          <p>Discover our delicious collection of sweets and treats</p>
        </div>

        {/* Search and Filter */}
        <SearchFilter
          categories={categories}
          onSearch={handleSearch}
          onFilterChange={handleFilterChange}
        />

        {/* Results Count */}
        <div className="results-info">
          <span>
            Showing {filteredSweets.length} of {sweets.length} sweets
          </span>
        </div>

        {/* Sweets Grid */}
        {filteredSweets.length > 0 ? (
          <div className="sweets-grid">
            {filteredSweets.map((sweet) => (
              <SweetCard
                key={sweet.id}
                sweet={sweet}
                onPurchase={handlePurchase}
              />
            ))}
          </div>
        ) : (
          <div className="no-results">
            <span className="no-results-icon">🔍</span>
            <h3>No sweets found</h3>
            <p>Try adjusting your search or filter criteria</p>
          </div>
        )}

        {/* Purchase Modal */}
        {showPurchaseModal && selectedSweet && (
          <PurchaseModal
            sweet={selectedSweet}
            onClose={() => {
              setShowPurchaseModal(false);
              setSelectedSweet(null);
            }}
            onPurchaseComplete={handlePurchaseComplete}
          />
        )}
      </div>
    </div>
  );
};

export default Dashboard;
