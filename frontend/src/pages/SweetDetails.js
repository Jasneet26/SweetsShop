import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import sweetService from '../services/sweetService';
import PurchaseModal from '../components/sweet/PurchaseModal';
import Loading from '../components/common/Loading';
import './SweetDetails.css';

/**
 * Sweet Details Page
 * Shows detailed information about a specific sweet
 */
const SweetDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [sweet, setSweet] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showPurchaseModal, setShowPurchaseModal] = useState(false);

  useEffect(() => {
    fetchSweet();
  }, [id]);

  const fetchSweet = async () => {
    try {
      const response = await sweetService.getSweetById(id);
      if (response.success) {
        setSweet(response.data);
      } else {
        toast.error('Sweet not found');
        navigate('/dashboard');
      }
    } catch (error) {
      toast.error('Failed to load sweet details');
      navigate('/dashboard');
    } finally {
      setLoading(false);
    }
  };

  const handlePurchaseComplete = () => {
    fetchSweet(); // Refresh to update quantity
  };

  if (loading) {
    return <Loading text="Loading sweet details..." />;
  }

  if (!sweet) {
    return null;
  }

  const defaultImage = 'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=800';

  return (
    <div className="sweet-details-page">
      <div className="container">
        {/* Back Button */}
        <button className="back-btn" onClick={() => navigate(-1)}>
          ← Back to Shop
        </button>

        <div className="sweet-details">
          {/* Image Section */}
          <div className="sweet-details-image">
            <img
              src={sweet.imageUrl || defaultImage}
              alt={sweet.name}
              onError={(e) => {
                e.target.src = defaultImage;
              }}
            />
            {sweet.quantity === 0 && (
              <div className="out-of-stock-overlay">Out of Stock</div>
            )}
          </div>

          {/* Info Section */}
          <div className="sweet-details-info">
            <span className="sweet-details-category">{sweet.category}</span>
            <h1 className="sweet-details-name">{sweet.name}</h1>
            
            <p className="sweet-details-description">
              {sweet.description || 'A delicious sweet treat from our collection.'}
            </p>

            <div className="sweet-details-meta">
              <div className="meta-item">
                <span className="meta-label">Price</span>
                <span className="meta-value price">₹{sweet.price.toFixed(2)}</span>
              </div>
              <div className="meta-item">
                <span className="meta-label">Availability</span>
                <span className={`meta-value stock ${sweet.quantity === 0 ? 'out' : sweet.quantity < 10 ? 'low' : ''}`}>
                  {sweet.quantity === 0 
                    ? 'Out of Stock' 
                    : sweet.quantity < 10 
                      ? `Only ${sweet.quantity} left` 
                      : `${sweet.quantity} in stock`}
                </span>
              </div>
            </div>

            {/* Purchase Button */}
            <button
              className={`btn btn-primary btn-lg ${!sweet.canPurchase ? 'disabled' : ''}`}
              onClick={() => setShowPurchaseModal(true)}
              disabled={!sweet.canPurchase}
            >
              {sweet.canPurchase ? '🛒 Add to Cart' : 'Currently Unavailable'}
            </button>

            {/* Additional Info */}
            <div className="sweet-details-extra">
              <div className="extra-item">
                <span className="extra-icon">✓</span>
                <span>Fresh quality guaranteed</span>
              </div>
              <div className="extra-item">
                <span className="extra-icon">✓</span>
                <span>Fast delivery available</span>
              </div>
              <div className="extra-item">
                <span className="extra-icon">✓</span>
                <span>Secure payment</span>
              </div>
            </div>
          </div>
        </div>

        {/* Purchase Modal */}
        {showPurchaseModal && (
          <PurchaseModal
            sweet={sweet}
            onClose={() => setShowPurchaseModal(false)}
            onPurchaseComplete={handlePurchaseComplete}
          />
        )}
      </div>
    </div>
  );
};

export default SweetDetails;
