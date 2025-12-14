import React, { useState } from 'react';
import { toast } from 'react-toastify';
import purchaseService from '../../services/purchaseService';
import './PurchaseModal.css';

/**
 * Purchase Modal Component
 * Handles the purchase flow for a sweet
 */
const PurchaseModal = ({ sweet, onClose, onPurchaseComplete }) => {
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(false);

  const totalPrice = sweet.price * quantity;

  const handleQuantityChange = (delta) => {
    const newQuantity = quantity + delta;
    if (newQuantity >= 1 && newQuantity <= sweet.quantity) {
      setQuantity(newQuantity);
    }
  };

  const handlePurchase = async () => {
    setLoading(true);
    try {
      const response = await purchaseService.purchaseSweet(sweet.id, quantity);
      if (response.success) {
        toast.success(`Successfully purchased ${quantity} ${sweet.name}!`);
        onPurchaseComplete && onPurchaseComplete(response.data);
        onClose();
      } else {
        toast.error(response.message || 'Purchase failed');
      }
    } catch (error) {
      const message = error.response?.data?.message || 'Purchase failed. Please try again.';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        {/* Header */}
        <div className="modal-header">
          <h2>Complete Your Purchase</h2>
          <button className="modal-close" onClick={onClose}>×</button>
        </div>

        {/* Body */}
        <div className="modal-body">
          {/* Sweet Info */}
          <div className="purchase-sweet-info">
            <img 
              src={sweet.imageUrl || 'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400'} 
              alt={sweet.name}
              className="purchase-sweet-image"
            />
            <div className="purchase-sweet-details">
              <h3>{sweet.name}</h3>
              <p className="sweet-category">{sweet.category}</p>
              <p className="sweet-price">₹{sweet.price.toFixed(2)} each</p>
              <p className="sweet-stock">{sweet.quantity} available</p>
            </div>
          </div>

          {/* Quantity Selector */}
          <div className="quantity-selector">
            <label>Quantity:</label>
            <div className="quantity-controls">
              <button 
                className="quantity-btn"
                onClick={() => handleQuantityChange(-1)}
                disabled={quantity <= 1}
              >
                -
              </button>
              <span className="quantity-value">{quantity}</span>
              <button 
                className="quantity-btn"
                onClick={() => handleQuantityChange(1)}
                disabled={quantity >= sweet.quantity}
              >
                +
              </button>
            </div>
          </div>

          {/* Total */}
          <div className="purchase-total">
            <span>Total:</span>
            <span className="total-price">₹{totalPrice.toFixed(2)}</span>
          </div>
        </div>

        {/* Footer */}
        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={onClose}>
            Cancel
          </button>
          <button 
            className="btn btn-primary"
            onClick={handlePurchase}
            disabled={loading}
          >
            {loading ? 'Processing...' : 'Confirm Purchase'}
          </button>
        </div>
      </div>
    </div>
  );
};

export default PurchaseModal;
