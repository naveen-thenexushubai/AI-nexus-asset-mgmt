import React, { useState, useEffect } from 'react';
import { assignmentAPI, employeeAPI, assetAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from './LoadingSpinner';
import Notification from './Notification';
import './AssignmentList.css';

function AssignmentList() {
  const { isAdmin } = useAuth();
  const [assignments, setAssignments] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [assets, setAssets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [notification, setNotification] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState({
    employeeId: '',
    assetId: '',
    notes: '',
  });
  const [formErrors, setFormErrors] = useState({});

  useEffect(() => {
    fetchAllData();
  }, []);

  const fetchAllData = async () => {
    try {
      setLoading(true);
      setError(null);
      const [assignmentsData, employeesData, assetsData] = await Promise.all([
        assignmentAPI.getAll(),
        employeeAPI.getAll(),
        assetAPI.getAll(),
      ]);
      setAssignments(assignmentsData);
      setEmployees(employeesData);
      setAssets(assetsData);
    } catch (err) {
      setError(err.message || 'Failed to load data');
      console.error('Error fetching data:', err);
    } finally {
      setLoading(false);
    }
  };

  const getActiveEmployees = () => {
    return employees.filter(emp => emp.status === 'ACTIVE');
  };

  const getAvailableAssets = () => {
    return assets.filter(asset => asset.status === 'AVAILABLE');
  };

  const getEmployeeName = (employeeId) => {
    const employee = employees.find(emp => emp.id === employeeId);
    return employee ? `${employee.firstName} ${employee.lastName}` : 'Unknown';
  };

  const getAssetName = (assetId) => {
    const asset = assets.find(a => a.id === assetId);
    return asset ? `${asset.assetTag} - ${asset.name}` : 'Unknown';
  };

  const openAssignModal = () => {
    setFormData({
      employeeId: '',
      assetId: '',
      notes: '',
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setFormData({
      employeeId: '',
      assetId: '',
      notes: '',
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

    if (!formData.employeeId) {
      errors.employeeId = 'Employee is required';
    }

    if (!formData.assetId) {
      errors.assetId = 'Asset is required';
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
      const assignmentData = {
        employee: { id: parseInt(formData.employeeId) },
        asset: { id: parseInt(formData.assetId) },
        notes: formData.notes,
      };

      await assignmentAPI.create(assignmentData);
      setNotification({
        message: 'Asset assigned successfully!',
        type: 'success',
      });
      await fetchAllData();
      closeModal();
    } catch (err) {
      setFormErrors({
        submit: err.message || 'Failed to assign asset',
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleReturn = async (assignmentId) => {
    try {
      await assignmentAPI.returnAsset(assignmentId);
      setNotification({
        message: 'Asset returned successfully!',
        type: 'success',
      });
      await fetchAllData();
    } catch (err) {
      setError(err.message || 'Failed to return asset');
    }
  };

  const formatDate = (dateString) => {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleDateString();
  };

  if (loading) {
    return (
      <div className="assignment-list">
        <h2>Assignment Management</h2>
        <LoadingSpinner message="Loading assignments..." />
      </div>
    );
  }

  return (
    <div className="assignment-list">
      {notification && (
        <Notification
          message={notification.message}
          type={notification.type}
          onClose={() => setNotification(null)}
        />
      )}

      <div className="header">
        <h2>Assignment Management</h2>
        {isAdmin() && (
          <button onClick={openAssignModal} className="btn btn-primary">
            Assign Asset
          </button>
        )}
      </div>

      {error && (
        <div className="error-message">
          {error}
          <button onClick={() => setError(null)} className="close-btn">×</button>
        </div>
      )}

      <div className="table-container">
        <table className="assignment-table">
          <thead>
            <tr>
              <th>Employee</th>
              <th>Asset</th>
              <th>Assigned Date</th>
              <th>Return Date</th>
              <th>Status</th>
              {isAdmin() && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {assignments.length === 0 ? (
              <tr>
                <td colSpan={isAdmin() ? "6" : "5"} className="no-data">No assignments found</td>
              </tr>
            ) : (
              assignments.map(assignment => (
                <tr key={assignment.id}>
                  <td>{getEmployeeName(assignment.employee?.id)}</td>
                  <td>{getAssetName(assignment.asset?.id)}</td>
                  <td>{formatDate(assignment.assignedDate)}</td>
                  <td>{formatDate(assignment.returnDate)}</td>
                  <td>
                    <span className={`status-badge status-${assignment.status.toLowerCase()}`}>
                      {assignment.status}
                    </span>
                  </td>
                  {isAdmin() && (
                    <td className="actions">
                      {assignment.status === 'ACTIVE' && (
                        <button
                          onClick={() => handleReturn(assignment.id)}
                          className="btn btn-return"
                          title="Return Asset"
                        >
                          Return
                        </button>
                      )}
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
              <h3>Assign Asset</h3>
              <button onClick={closeModal} className="close-btn">×</button>
            </div>
            <form onSubmit={handleSubmit} className="modal-body">
              <div className="form-group">
                <label htmlFor="employeeId">Employee *</label>
                <select
                  id="employeeId"
                  name="employeeId"
                  value={formData.employeeId}
                  onChange={handleInputChange}
                  className={formErrors.employeeId ? 'error' : ''}
                >
                  <option value="">Select an employee</option>
                  {getActiveEmployees().map(employee => (
                    <option key={employee.id} value={employee.id}>
                      {employee.firstName} {employee.lastName} - {employee.department}
                    </option>
                  ))}
                </select>
                {formErrors.employeeId && (
                  <span className="error-text">{formErrors.employeeId}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="assetId">Asset *</label>
                <select
                  id="assetId"
                  name="assetId"
                  value={formData.assetId}
                  onChange={handleInputChange}
                  className={formErrors.assetId ? 'error' : ''}
                >
                  <option value="">Select an asset</option>
                  {getAvailableAssets().map(asset => (
                    <option key={asset.id} value={asset.id}>
                      {asset.assetTag} - {asset.name} ({asset.category})
                    </option>
                  ))}
                </select>
                {formErrors.assetId && (
                  <span className="error-text">{formErrors.assetId}</span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="notes">Notes</label>
                <textarea
                  id="notes"
                  name="notes"
                  value={formData.notes}
                  onChange={handleInputChange}
                  rows="4"
                  placeholder="Add any notes about this assignment..."
                />
              </div>

              {formErrors.submit && (
                <div className="error-message">{formErrors.submit}</div>
              )}

              <div className="modal-footer">
                <button type="button" onClick={closeModal} className="btn btn-secondary" disabled={submitting}>
                  Cancel
                </button>
                <button type="submit" className={`btn btn-primary ${submitting ? 'btn-loading' : ''}`} disabled={submitting}>
                  {submitting ? 'Assigning...' : 'Assign'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default AssignmentList;
