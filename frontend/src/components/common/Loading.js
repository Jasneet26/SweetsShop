import React from 'react';
import './Loading.css';

/**
 * Loading Spinner Component
 */
const Loading = ({ text = 'Loading...' }) => {
  return (
    <div className="loading-container">
      <div className="loading-spinner">
        <div className="spinner-ring"></div>
        <span className="spinner-icon">🍬</span>
      </div>
      <p className="loading-text">{text}</p>
    </div>
  );
};

export default Loading;
