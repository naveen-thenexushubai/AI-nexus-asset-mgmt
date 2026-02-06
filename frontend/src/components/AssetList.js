import React, { useState, useEffect } from 'react';
import { assetAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from './LoadingSpinner';
import Notification from './Notification';
import './AssetList.css';

function AssetList() {
  const { isAdmin } = useAuth();
  const [assets, setAssets] = useState([]);
  const [filteredAssets, setFilteredAssets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [notification, setNotification] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingAsset, setEditingAsset] = useState(null);
  const [formData, setFormData] = useState({
    assetTag: '',
    name: '',
    category: '',
    brand: '',
    model: '',
    serialNumber: '',
    purchaseDate: '',
    purchasePrice: '',
  });
  const [formErrors, setFormErrors] = useState({});
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [categoryFilter, setCategoryFilter] = useState('ALL');
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [deleteAssetId, setDeleteAssetId] = useState(null);

  const ASSET_STATUSES = ['AVAILABLE', 'ASSIGNED', 'MAINTENANCE', 'RETIRED'];
  const ASSET_CATEGORIES = ['LAPTOP', 'MONITOR', 'PHONE', 'LICENSE', 'KEYBOARD', 'MOUSE', 'HEADSET', 'OTHER'];

  useEffect(() => {
    fetchAssets();
  }, []);

  useEffect(() => {
    applyFilters();
  }, [assets, statusFilter, categoryFilter]);

  const fetchAssets = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await assetAPI.getAll();
      setAssets(data);
    } catch (err) {
      setError(err.message || 'Failed to load assets');
      console.error('Error fetching assets:', err);
    } finally {
      setLoading(false);
    }
  };

  const applyFilters = () => {
    let filtered = [...assets];

    if (statusFilter !== 'ALL') {
      filtered = filtered.filter(asset => asset.status === statusFilter);
    }

    if (categoryFilter !== 'ALL') {
      filtered = filtered.filter(asset => asset.category === categoryFilter);
    }

    setFilteredAssets(filtered);
  };

  const openAddModal = () => {
    setEditingAsset(null);
    setFormData({
      assetTag: '',
      name: '',
      category: '',
      brand: '',
      model: '',
      serialNumber: '',
      purchaseDate: '',
      purchasePrice: '',
    });
    setFormErrors({});
    setShowModal(true);
  };

  const openEditModal = (asset) => {
    setEditingAsset(asset);
    setFormData({
      assetTag: asset.assetTag || '',
      name: asset.name || '',
      category: asset.category || '',
      brand: asset.brand || '',
      model: asset.model || '',
      serialNumber: asset.serialNumber || '',
      purchaseDate: asset.purchaseDate || '',
      purchasePrice: asset.purchasePrice || '',
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingAsset(null);
    setFormData({
      assetTag: '',
      name: '',
      category: '',
      brand: '',
      model: '',
      serialNumber: '',
      purchaseDate: '',
      purchasePrice: '',
    });
    setFormErrors({});
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value,
    }));
    // Clear error for this field when user starts typing
    if (formErrors[name]) {
      setFormErrors(prev => ({
        ...prev,
        [name]: '',
      }));
    }
  };

  const validateForm = () => {
    const errors = {};

    if (!formData.assetTag.trim()) {
      errors.assetTag = 'Asset tag is required';
    }

    if (!formData.name.trim()) {
      errors.name = 'Name is required';
    }

    if (!formData.category) {
      errors.category = 'Category is required';
    }

    if (!formData.brand.trim()) {
      errors.brand = 'Brand is required';
    }

    if (!formData.model.trim()) {
      errors.model = 'Model is required';
    }

    if (!formData.serialNumber.trim()) {
      errors.serialNumber = 'Serial number is required';
    }

    if (!formData.purchaseDate) {
      errors.purchaseDate = 'Purchase date is required';
    }

    if (!formData.purchasePrice || parseFloat(formData.purchasePrice) <= 0) {
      errors.purchasePrice = 'Valid purchase price is required';
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    try {
      setSubmitting(true);
      const assetData = {
        ...formData,
        purchasePrice: parseFloat(formData.purchasePrice),
        status: editingAsset ? editingAsset.status : 'AVAILABLE',
      };

      if (editingAsset) {
        await assetAPI.update(editingAsset.id, assetData);
        setNotification({
          message: 'Asset updated successfully!',
          type: 'success',
        });
      } else {
        await assetAPI.create(assetData);
        setNotification({
          message: 'Asset created successfully!',
          type: 'success',
        });
      }

      await fetchAssets();
      closeModal();
    } catch (err) {
      setFormErrors({
        submit: err.message || 'Failed to save asset',
      });
    } finally {
      setSubmitting(false);
    }
  };

  const openDeleteConfirm = (id) => {
    setDeleteAssetId(id);
    setShowDeleteConfirm(true);
  };

  const closeDeleteConfirm = () => {
    setDeleteAssetId(null);
    setShowDeleteConfirm(false);
  };

  const handleDelete = async () => {
    if (!deleteAssetId) return;

    try {
      await assetAPI.delete(deleteAssetId);
      setNotification({
        message: 'Asset deleted successfully!',
        type: 'success',
      });
      await fetchAssets();
      closeDeleteConfirm();
    } catch (err) {
      setError(err.message || 'Failed to delete asset');
      closeDeleteConfirm();
    }
  };

  if (loading) {
    return (
      <div className="asset-list">
        <h2>Asset Management</h2>
        <LoadingSpinner message="Loading assets..." />
      </div>
    );
  }

  return (
    <div className="asset-list">
      {notification && (
        <Notification
          message={notification.message}
          type={notification.type}
          onClose={() => setNotification(null)}
        />
      )}

      <div className="header">
        <h2>Asset Management</h2>
        {isAdmin() && (
          <button onClick={openAddModal} className="btn btn-primary">
            Add Asset
          </button>
        )}
      </div>

      {error && (
        <div className="error-message">
          {error}
          <button onClick={() => setError(null)} className="close-btn">×</button>
        </div>
      )}

      <div className="filters">
        <div className="filter-group">
          <label htmlFor="statusFilter">Status:</label>
          <select
            id="statusFilter"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="filter-select"
          >
            <option value="ALL">All</option>
            {ASSET_STATUSES.map(status => (
              <option key={status} value={status}>{status}</option>
            ))}
          </select>
        </div>

        <div className="filter-group">
          <label htmlFor="categoryFilter">Category:</label>
          <select
            id="categoryFilter"
            value={categoryFilter}
            onChange={(e) => setCategoryFilter(e.target.value)}
            className="filter-select"
          >
            <option value="ALL">All</option>
            {ASSET_CATEGORIES.map(category => (
              <option key={category} value={category}>{category}</option>
            ))}
          </select>
        </div>
      </div>

      <div className="table-container">
        <table className="asset-table">
          <thead>
            <tr>
              <th>Asset Tag</th>
              <th>Name</th>
              <th>Category</th>
              <th>Brand</th>
              <th>Model</th>
              <th>Status</th>
              {isAdmin() && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {filteredAssets.length === 0 ? (
              <tr>
                <td colSpan={isAdmin() ? "7" : "6"} className="no-data">No assets found</td>
              </tr>
            ) : (
              filteredAssets.map(asset => (
                <tr key={asset.id}>
                  <td>{asset.assetTag}</td>
                  <td>{asset.name}</td>
                  <td>{asset.category}</td>
                  <td>{asset.brand}</td>
                  <td>{asset.model}</td>
                  <td>
                    <span className={`status-badge status-${asset.status.toLowerCase()}`}>
                      {asset.status}
                    </span>
                  </td>
                  {isAdmin() && (
                    <td className="actions">
                      <button
                        onClick={() => openEditModal(asset)}
                        className="btn btn-edit"
                        title="Edit"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => openDeleteConfirm(asset.id)}
                        className="btn btn-delete"
                        title="Delete"
                      >
                        Delete
                      </button>
                    </td>
                  )}
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={closeModal}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{editingAsset ? 'Edit Asset' : 'Add Asset'}</h3>
              <button onClick={closeModal} className="close-btn">×</button>
            </div>
            <form onSubmit={handleSubmit} className="modal-body">
              <div className="form-group">
                <label htmlFor="assetTag">Asset Tag *</label>
                <input
                  type="text"
                  id="assetTag"
                  name="assetTag"
                  value={formData.assetTag}
                  onChange={handleInputChange}
                  className={formErrors.assetTag ? 'error' : ''}
                  disabled={editingAsset !== null}
                />
                {formErrors.assetTag && (
                  <span className="error-text">{formErrors.assetTag}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="name">Name *</label>
                <input
                  type="text"
                  id="name"
                  name="name"
                  value={formData.name}
                  onChange={handleInputChange}
                  className={formErrors.name ? 'error' : ''}
                />
                {formErrors.name && (
                  <span className="error-text">{formErrors.name}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="category">Category *</label>
                <select
                  id="category"
                  name="category"
                  value={formData.category}
                  onChange={handleInputChange}
                  className={formErrors.category ? 'error' : ''}
                >
                  <option value="">Select a category</option>
                  {ASSET_CATEGORIES.map(category => (
                    <option key={category} value={category}>{category}</option>
                  ))}
                </select>
                {formErrors.category && (
                  <span className="error-text">{formErrors.category}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="brand">Brand *</label>
                <input
                  type="text"
                  id="brand"
                  name="brand"
                  value={formData.brand}
                  onChange={handleInputChange}
                  className={formErrors.brand ? 'error' : ''}
                />
                {formErrors.brand && (
                  <span className="error-text">{formErrors.brand}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="model">Model *</label>
                <input
                  type="text"
                  id="model"
                  name="model"
                  value={formData.model}
                  onChange={handleInputChange}
                  className={formErrors.model ? 'error' : ''}
                />
                {formErrors.model && (
                  <span className="error-text">{formErrors.model}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="serialNumber">Serial Number *</label>
                <input
                  type="text"
                  id="serialNumber"
                  name="serialNumber"
                  value={formData.serialNumber}
                  onChange={handleInputChange}
                  className={formErrors.serialNumber ? 'error' : ''}
                />
                {formErrors.serialNumber && (
                  <span className="error-text">{formErrors.serialNumber}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="purchaseDate">Purchase Date *</label>
                <input
                  type="date"
                  id="purchaseDate"
                  name="purchaseDate"
                  value={formData.purchaseDate}
                  onChange={handleInputChange}
                  className={formErrors.purchaseDate ? 'error' : ''}
                />
                {formErrors.purchaseDate && (
                  <span className="error-text">{formErrors.purchaseDate}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="purchasePrice">Purchase Price *</label>
                <input
                  type="number"
                  id="purchasePrice"
                  name="purchasePrice"
                  value={formData.purchasePrice}
                  onChange={handleInputChange}
                  className={formErrors.purchasePrice ? 'error' : ''}
                  step="0.01"
                  min="0"
                />
                {formErrors.purchasePrice && (
                  <span className="error-text">{formErrors.purchasePrice}</span>
                )}
              </div>

              {formErrors.submit && (
                <div className="error-message">{formErrors.submit}</div>
              )}

              <div className="modal-footer">
                <button type="button" onClick={closeModal} className="btn btn-secondary" disabled={submitting}>
                  Cancel
                </button>
                <button type="submit" className={`btn btn-primary ${submitting ? 'btn-loading' : ''}`} disabled={submitting}>
                  {submitting ? 'Saving...' : (editingAsset ? 'Update' : 'Create')}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {showDeleteConfirm && (
        <div className="modal-overlay" onClick={closeDeleteConfirm}>
          <div className="modal modal-small" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Confirm Delete</h3>
              <button onClick={closeDeleteConfirm} className="close-btn">×</button>
            </div>
            <div className="modal-body">
              <p>Are you sure you want to delete this asset? This action cannot be undone.</p>
            </div>
            <div className="modal-footer">
              <button onClick={closeDeleteConfirm} className="btn btn-secondary">
                Cancel
              </button>
              <button onClick={handleDelete} className="btn btn-delete">
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default AssetList;
