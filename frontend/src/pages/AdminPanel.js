import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import sweetService from '../services/sweetService';
import Loading from '../components/common/Loading';
import './AdminPanel.css';

/**
 * Admin Panel Page
 * Allows admins to manage sweets (CRUD operations)
 */
const AdminPanel = () => {
  const [sweets, setSweets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingSweet, setEditingSweet] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    category: '',
    price: '',
    quantity: '',
    description: '',
    imageUrl: '',
  });

  useEffect(() => {
    fetchSweets();
  }, []);

  const fetchSweets = async () => {
    try {
      const response = await sweetService.getAllSweets();
      if (response.success) {
        setSweets(response.data);
      }
    } catch (error) {
      toast.error('Failed to load sweets');
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const openAddModal = () => {
    setEditingSweet(null);
    setFormData({
      name: '',
      category: '',
      price: '',
      quantity: '',
      description: '',
      imageUrl: '',
    });
    setShowModal(true);
  };

  const openEditModal = (sweet) => {
    setEditingSweet(sweet);
    setFormData({
      name: sweet.name,
      category: sweet.category,
      price: sweet.price.toString(),
      quantity: sweet.quantity.toString(),
      description: sweet.description || '',
      imageUrl: sweet.imageUrl || '',
    });
    setShowModal(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const data = {
        ...formData,
        price: parseFloat(formData.price),
        quantity: parseInt(formData.quantity),
      };

      let response;
      if (editingSweet) {
        response = await sweetService.updateSweet(editingSweet.id, data);
        toast.success('Sweet updated successfully!');
      } else {
        response = await sweetService.createSweet(data);
        toast.success('Sweet created successfully!');
      }

      setShowModal(false);
      fetchSweets();
    } catch (error) {
      const message = error.response?.data?.message || 'Operation failed';
      toast.error(message);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this sweet?')) {
      try {
        await sweetService.deleteSweet(id);
        toast.success('Sweet deleted successfully!');
        fetchSweets();
      } catch (error) {
        toast.error('Failed to delete sweet');
      }
    }
  };

  const handleRestock = async (id) => {
    const quantity = prompt('Enter quantity to add:');
    if (quantity && !isNaN(quantity) && parseInt(quantity) > 0) {
      try {
        await sweetService.restockSweet(id, parseInt(quantity));
        toast.success('Sweet restocked successfully!');
        fetchSweets();
      } catch (error) {
        toast.error('Failed to restock sweet');
      }
    }
  };

  if (loading) {
    return <Loading text="Loading admin panel..." />;
  }

  return (
    <div className="admin-panel">
      <div className="container">
        <div className="admin-header">
          <h1>🛠️ Admin Panel</h1>
          <button className="btn btn-primary" onClick={openAddModal}>
            + Add New Sweet
          </button>
        </div>

        {/* Sweets Table */}
        <div className="admin-table-container">
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Category</th>
                <th>Price</th>
                <th>Quantity</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {sweets.map((sweet) => (
                <tr key={sweet.id}>
                  <td>#{sweet.id}</td>
                  <td>
                    <div className="sweet-name-cell">
                      <img
                        src={sweet.imageUrl || 'https://via.placeholder.com/40'}
                        alt={sweet.name}
                        className="sweet-thumbnail"
                      />
                      {sweet.name}
                    </div>
                  </td>
                  <td>{sweet.category}</td>
                  <td>₹{sweet.price.toFixed(2)}</td>
                  <td>{sweet.quantity}</td>
                  <td>
                    <span className={`status-badge ${sweet.quantity === 0 ? 'out-of-stock' : sweet.quantity < 10 ? 'low-stock' : 'in-stock'}`}>
                      {sweet.quantity === 0 ? 'Out of Stock' : sweet.quantity < 10 ? 'Low Stock' : 'In Stock'}
                    </span>
                  </td>
                  <td>
                    <div className="action-buttons">
                      <button
                        className="btn-action btn-edit"
                        onClick={() => openEditModal(sweet)}
                        title="Edit"
                      >
                        ✏️
                      </button>
                      <button
                        className="btn-action btn-restock"
                        onClick={() => handleRestock(sweet.id)}
                        title="Restock"
                      >
                        📦
                      </button>
                      <button
                        className="btn-action btn-delete"
                        onClick={() => handleDelete(sweet.id)}
                        title="Delete"
                      >
                        🗑️
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {/* Add/Edit Modal */}
        {showModal && (
          <div className="modal-overlay" onClick={() => setShowModal(false)}>
            <div className="modal-content admin-modal" onClick={(e) => e.stopPropagation()}>
              <div className="modal-header">
                <h2>{editingSweet ? 'Edit Sweet' : 'Add New Sweet'}</h2>
                <button className="modal-close" onClick={() => setShowModal(false)}>
                  ×
                </button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  <div className="form-row">
                    <div className="form-group">
                      <label className="form-label">Name *</label>
                      <input
                        type="text"
                        name="name"
                        value={formData.name}
                        onChange={handleInputChange}
                        className="form-input"
                        required
                      />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Category *</label>
                      <input
                        type="text"
                        name="category"
                        value={formData.category}
                        onChange={handleInputChange}
                        className="form-input"
                        required
                      />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group">
                      <label className="form-label">Price *</label>
                      <input
                        type="number"
                        name="price"
                        value={formData.price}
                        onChange={handleInputChange}
                        className="form-input"
                        step="0.01"
                        min="0.01"
                        required
                      />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Quantity *</label>
                      <input
                        type="number"
                        name="quantity"
                        value={formData.quantity}
                        onChange={handleInputChange}
                        className="form-input"
                        min="0"
                        required
                      />
                    </div>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Description</label>
                    <textarea
                      name="description"
                      value={formData.description}
                      onChange={handleInputChange}
                      className="form-input"
                      rows="3"
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Image URL</label>
                    <input
                      type="url"
                      name="imageUrl"
                      value={formData.imageUrl}
                      onChange={handleInputChange}
                      className="form-input"
                      placeholder="https://example.com/image.jpg"
                    />
                  </div>
                </div>
                <div className="modal-footer">
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => setShowModal(false)}
                  >
                    Cancel
                  </button>
                  <button type="submit" className="btn btn-primary">
                    {editingSweet ? 'Update Sweet' : 'Create Sweet'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminPanel;
