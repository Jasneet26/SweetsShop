import React from 'react';
import { useNavigate } from 'react-router-dom';
import './SweetCard.css';

/**
 * Sweet Card Component
 * Displays a single sweet item in the shop
 */

// Get category color class based on category name
const getCategoryColorClass = (category) => {
  const categoryLower = category?.toLowerCase() || '';
  if (categoryLower.includes('chocolate')) return 'category-chocolates';
  if (categoryLower.includes('cake')) return 'category-cakes';
  if (categoryLower.includes('traditional')) return 'category-traditional';
  if (categoryLower.includes('candy')) return 'category-candy';
  if (categoryLower.includes('ice cream') || categoryLower.includes('ice-cream')) return 'category-ice-cream';
  if (categoryLower.includes('pastry')) return 'category-pastry';
  if (categoryLower.includes('cookie')) return 'category-cookies';
  return 'category-default';
};

const SweetCard = ({ sweet, onPurchase }) => {
  const navigate = useNavigate();
  const { id, name, category, price, quantity, description, imageUrl, canPurchase } = sweet;

  const handleViewDetails = () => {
    navigate(`/sweets/${id}`);
  };

  const defaultImage = 'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400';

  return (
    <div className="sweet-card">
      {/* Image */}
      <div className="sweet-card-image">
        <img 
          src={imageUrl || defaultImage} 
          alt={name}
          onError={(e) => {
            e.target.src = defaultImage;
          }}
        />
        <span className={`sweet-card-category ${getCategoryColorClass(category)}`}>{category}</span>
        {quantity === 0 && (
          <div className="out-of-stock-badge">Out of Stock</div>
        )}
      </div>

      {/* Content */}
      <div className="sweet-card-content">
        <h3 className="sweet-card-name">{name}</h3>
        <p className="sweet-card-description">
          {description ? (description.length > 80 ? `${description.substring(0, 80)}...` : description) : 'Delicious sweet treat'}
        </p>
        
        <div className="sweet-card-details">
          <span className="sweet-card-price">₹{price.toFixed(2)}</span>
          <span className={`sweet-card-stock ${quantity === 0 ? 'out' : quantity < 10 ? 'low' : ''}`}>
            {quantity === 0 ? 'Out of Stock' : quantity < 10 ? `Only ${quantity} left` : `${quantity} in stock`}
          </span>
        </div>

        {/* Actions */}
        <div className="sweet-card-actions">
          <button 
            className="btn btn-secondary btn-sm"
            onClick={handleViewDetails}
          >
            View Details
          </button>
          <button 
            className={`btn btn-primary btn-sm ${!canPurchase ? 'disabled' : ''}`}
            onClick={() => onPurchase && onPurchase(sweet)}
            disabled={!canPurchase}
          >
            {canPurchase ? 'Buy Now' : 'Unavailable'}
          </button>
        </div>
      </div>
    </div>
  );
};

export default SweetCard;
