import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import AssetList from './AssetList';
import { assetAPI } from '../services/api';

// Mock the API
jest.mock('../services/api', () => ({
  assetAPI: {
    getAll: jest.fn(),
    create: jest.fn(),
    update: jest.fn(),
    delete: jest.fn(),
  },
}));

describe('AssetList Component', () => {
  const mockAssets = [
    {
      id: 1,
      assetTag: 'LAP-001',
      name: 'MacBook Pro 16',
      category: 'LAPTOP',
      brand: 'Apple',
      model: 'MacBook Pro M3',
      serialNumber: 'C02XYZ123',
      purchaseDate: '2024-01-10',
      purchasePrice: 2499.99,
      status: 'AVAILABLE',
    },
    {
      id: 2,
      assetTag: 'MON-001',
      name: 'Dell Monitor',
      category: 'MONITOR',
      brand: 'Dell',
      model: 'U2720Q',
      serialNumber: 'CN-ABC456',
      purchaseDate: '2024-01-15',
      purchasePrice: 599.99,
      status: 'ASSIGNED',
    },
    {
      id: 3,
      assetTag: 'LAP-002',
      name: 'ThinkPad X1',
      category: 'LAPTOP',
      brand: 'Lenovo',
      model: 'X1 Carbon',
      serialNumber: 'PF-DEF789',
      purchaseDate: '2024-02-01',
      purchasePrice: 1899.99,
      status: 'MAINTENANCE',
    },
  ];

  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders component and displays assets', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssetList />);

    expect(screen.getByText('Loading assets...')).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
      expect(screen.getByText('MacBook Pro 16')).toBeInTheDocument();
      expect(screen.getByText('Dell Monitor')).toBeInTheDocument();
    });

    expect(assetAPI.getAll).toHaveBeenCalledTimes(1);
  });

  test('opens add asset modal when Add Asset button is clicked', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    const addButton = screen.getByText('Add Asset');
    fireEvent.click(addButton);

    expect(screen.getByText('Add Asset', { selector: 'h3' })).toBeInTheDocument();
    expect(screen.getByLabelText(/Asset Tag/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/^Name/i)).toBeInTheDocument();
    expect(document.getElementById('category')).toBeInTheDocument();
  });

  test('validates required fields in form', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Add Asset'));

    const submitButton = screen.getByText('Create');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText('Asset tag is required')).toBeInTheDocument();
      expect(screen.getByText('Name is required')).toBeInTheDocument();
      expect(screen.getByText('Category is required')).toBeInTheDocument();
      expect(screen.getByText('Brand is required')).toBeInTheDocument();
      expect(screen.getByText('Model is required')).toBeInTheDocument();
    });

    expect(assetAPI.create).not.toHaveBeenCalled();
  });

  test('validates purchase price is positive', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Add Asset'));
    
    fireEvent.change(screen.getByLabelText(/Asset Tag/i), {
      target: { value: 'TEST-001' },
    });
    fireEvent.change(screen.getByLabelText(/^Name/i), {
      target: { value: 'Test Asset' },
    });
    
    const categorySelect = document.getElementById('category');
    fireEvent.change(categorySelect, {
      target: { value: 'LAPTOP' },
    });
    
    fireEvent.change(screen.getByLabelText(/Brand/i), {
      target: { value: 'Test Brand' },
    });
    fireEvent.change(screen.getByLabelText(/Model/i), {
      target: { value: 'Test Model' },
    });
    fireEvent.change(screen.getByLabelText(/Serial Number/i), {
      target: { value: 'SN-123' },
    });
    fireEvent.change(screen.getByLabelText(/Purchase Date/i), {
      target: { value: '2024-01-01' },
    });
    fireEvent.change(screen.getByLabelText(/Purchase Price/i), {
      target: { value: '-100' },
    });

    const submitButton = screen.getByText('Create');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText('Valid purchase price is required')).toBeInTheDocument();
    });

    expect(assetAPI.create).not.toHaveBeenCalled();
  });

  test('creates new asset successfully', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);
    assetAPI.create.mockResolvedValue({
      id: 4,
      assetTag: 'PHN-001',
      name: 'iPhone 15',
      category: 'PHONE',
      brand: 'Apple',
      model: 'iPhone 15 Pro',
      serialNumber: 'IMEI-123456',
      purchaseDate: '2024-03-01',
      purchasePrice: 999.99,
      status: 'AVAILABLE',
    });

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Add Asset'));

    fireEvent.change(screen.getByLabelText(/Asset Tag/i), {
      target: { value: 'PHN-001' },
    });
    fireEvent.change(screen.getByLabelText(/^Name/i), {
      target: { value: 'iPhone 15' },
    });
    
    const categorySelect = document.getElementById('category');
    fireEvent.change(categorySelect, {
      target: { value: 'PHONE' },
    });
    
    fireEvent.change(screen.getByLabelText(/Brand/i), {
      target: { value: 'Apple' },
    });
    fireEvent.change(screen.getByLabelText(/Model/i), {
      target: { value: 'iPhone 15 Pro' },
    });
    fireEvent.change(screen.getByLabelText(/Serial Number/i), {
      target: { value: 'IMEI-123456' },
    });
    fireEvent.change(screen.getByLabelText(/Purchase Date/i), {
      target: { value: '2024-03-01' },
    });
    fireEvent.change(screen.getByLabelText(/Purchase Price/i), {
      target: { value: '999.99' },
    });

    const submitButton = screen.getByText('Create');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(assetAPI.create).toHaveBeenCalledWith({
        assetTag: 'PHN-001',
        name: 'iPhone 15',
        category: 'PHONE',
        brand: 'Apple',
        model: 'iPhone 15 Pro',
        serialNumber: 'IMEI-123456',
        purchaseDate: '2024-03-01',
        purchasePrice: 999.99,
        status: 'AVAILABLE',
      });
    });
  });

  test('updates existing asset successfully', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);
    assetAPI.update.mockResolvedValue({
      ...mockAssets[0],
      name: 'Updated MacBook',
    });

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    const editButtons = screen.getAllByText('Edit');
    fireEvent.click(editButtons[0]);

    await waitFor(() => {
      expect(screen.getByText('Edit Asset', { selector: 'h3' })).toBeInTheDocument();
    });

    const nameInput = screen.getByLabelText(/^Name/i);
    fireEvent.change(nameInput, { target: { value: 'Updated MacBook' } });

    const updateButton = screen.getByText('Update');
    fireEvent.click(updateButton);

    await waitFor(() => {
      expect(assetAPI.update).toHaveBeenCalledWith(1, expect.objectContaining({
        name: 'Updated MacBook',
      }));
    });
  });

  test('deletes asset with confirmation', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);
    assetAPI.delete.mockResolvedValue({});

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    const deleteButtons = screen.getAllByTitle('Delete');
    fireEvent.click(deleteButtons[0]);

    await waitFor(() => {
      expect(screen.getByText('Confirm Delete')).toBeInTheDocument();
    });

    // Find the delete button in the modal footer
    const modalFooter = document.querySelector('.modal-footer');
    const confirmButton = modalFooter.querySelector('.btn-delete');
    fireEvent.click(confirmButton);

    await waitFor(() => {
      expect(assetAPI.delete).toHaveBeenCalledWith(1);
    });
  });

  test('filters assets by status', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
      expect(screen.getByText('MON-001')).toBeInTheDocument();
    });

    const statusFilter = screen.getByLabelText(/Status:/i);
    fireEvent.change(statusFilter, { target: { value: 'AVAILABLE' } });

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
      expect(screen.queryByText('MON-001')).not.toBeInTheDocument();
      expect(screen.queryByText('LAP-002')).not.toBeInTheDocument();
    });
  });

  test('filters assets by category', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    const categoryFilter = screen.getByLabelText(/Category:/i);
    fireEvent.change(categoryFilter, { target: { value: 'LAPTOP' } });

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
      expect(screen.getByText('LAP-002')).toBeInTheDocument();
      expect(screen.queryByText('MON-001')).not.toBeInTheDocument();
    });
  });

  test('disables asset tag field when editing', async () => {
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssetList />);

    await waitFor(() => {
      expect(screen.getByText('LAP-001')).toBeInTheDocument();
    });

    const editButtons = screen.getAllByText('Edit');
    fireEvent.click(editButtons[0]);

    await waitFor(() => {
      expect(screen.getByText('Edit Asset', { selector: 'h3' })).toBeInTheDocument();
    });

    const assetTagInput = screen.getByLabelText(/Asset Tag/i);
    expect(assetTagInput).toBeDisabled();
    expect(assetTagInput).toHaveValue('LAP-001');
  });
});
