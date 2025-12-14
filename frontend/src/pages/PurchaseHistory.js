import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import purchaseService from '../services/purchaseService';
import Loading from '../components/common/Loading';
import './PurchaseHistory.css';

/**
 * Purchase History Page
 * Shows user's purchase history
 */
const PurchaseHistory = () => {
  const [purchases, setPurchases] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchPurchases();
  }, []);

  const fetchPurchases = async () => {
    try {
      const response = await purchaseService.getPurchaseHistory();
      if (response.success) {
        setPurchases(response.data);
      }
    } catch (error) {
      toast.error('Failed to load purchase history');
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  if (loading) {
    return <Loading text="Loading purchase history..." />;
  }

  return (
    <div className="purchase-history-page">
      <div className="container">
        <div className="page-header">
          <h1>📦 My Orders</h1>
          <p>View your purchase history</p>
        </div>

        {purchases.length > 0 ? (
          <div className="purchases-list">
            {purchases.map((purchase) => (
              <div key={purchase.id} className="purchase-item">
                <div className="purchase-header">
                  <span className="purchase-id">Order #{purchase.id}</span>
                  <span className="purchase-date">{formatDate(purchase.purchasedAt)}</span>
                </div>
                <div className="purchase-body">
                  <div className="purchase-sweet">
                    <h3>{purchase.sweetName}</h3>
                    <p>Quantity: {purchase.quantity}</p>
                  </div>
                  <div className="purchase-pricing">
                    <span className="unit-price">₹{purchase.unitPrice.toFixed(2)} each</span>
                    <span className="total-price">₹{purchase.totalPrice.toFixed(2)}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="no-purchases">
            <span className="no-purchases-icon">🛍️</span>
            <h3>No purchases yet</h3>
            <p>Start shopping to see your orders here!</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default PurchaseHistory;
