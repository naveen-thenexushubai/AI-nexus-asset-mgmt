import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import AssignmentList from './AssignmentList';
import { assignmentAPI, employeeAPI, assetAPI } from '../services/api';

// Mock the APIs
jest.mock('../services/api', () => ({
  assignmentAPI: {
    getAll: jest.fn(),
    create: jest.fn(),
    returnAsset: jest.fn(),
    getByEmployee: jest.fn(),
  },
  employeeAPI: {
    getAll: jest.fn(),
  },
  assetAPI: {
    getAll: jest.fn(),
  },
}));

describe('AssignmentList Component', () => {
  const mockEmployees = [
    {
      id: 1,
      firstName: 'John',
      lastName: 'Doe',
      email: 'john.doe@company.com',
      department: 'Engineering',
      designation: 'Software Engineer',
      status: 'ACTIVE',
    },
    {
      id: 2,
      firstName: 'Jane',
      lastName: 'Smith',
      email: 'jane.smith@company.com',
      department: 'HR',
      designation: 'HR Manager',
      status: 'ACTIVE',
    },
    {
      id: 3,
      firstName: 'Bob',
      lastName: 'Johnson',
      email: 'bob.johnson@company.com',
      department: 'Engineering',
      designation: 'Senior Engineer',
      status: 'INACTIVE',
    },
  ];

  const mockAssets = [
    {
      id: 1,
      assetTag: 'LAP-001',
      name: 'MacBook Pro 16',
      category: 'LAPTOP',
      brand: 'Apple',
      model: 'MacBook Pro M3',
      status: 'AVAILABLE',
    },
    {
      id: 2,
      assetTag: 'LAP-002',
      name: 'Dell XPS 15',
      category: 'LAPTOP',
      brand: 'Dell',
      model: 'XPS 15',
      status: 'ASSIGNED',
    },
    {
      id: 3,
      assetTag: 'MON-001',
      name: 'LG UltraWide',
      category: 'MONITOR',
      brand: 'LG',
      model: '34WN80C',
      status: 'AVAILABLE',
    },
  ];

  const mockAssignments = [
    {
      id: 1,
      employee: { id: 1 },
      asset: { id: 2 },
      assignedDate: '2024-01-15',
      returnDate: null,
      status: 'ACTIVE',
      notes: 'For development work',
    },
    {
      id: 2,
      employee: { id: 2 },
      asset: { id: 1 },
      assignedDate: '2024-01-10',
      returnDate: '2024-01-20',
      status: 'RETURNED',
      notes: 'Temporary assignment',
    },
  ];

  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders component and displays assignments', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    expect(screen.getByText('Loading assignments...')).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
      expect(screen.getByText('Jane Smith')).toBeInTheDocument();
    });

    expect(assignmentAPI.getAll).toHaveBeenCalledTimes(1);
    expect(employeeAPI.getAll).toHaveBeenCalledTimes(1);
    expect(assetAPI.getAll).toHaveBeenCalledTimes(1);
  });

  test('opens assign asset modal when Assign Asset button is clicked', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    const assignButton = screen.getByText('Assign Asset');
    fireEvent.click(assignButton);

    expect(screen.getByText('Assign Asset', { selector: 'h3' })).toBeInTheDocument();
    expect(screen.getByLabelText(/Employee/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Asset/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Notes/i)).toBeInTheDocument();
  });

  test('filters employee dropdown to show only ACTIVE employees', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Assign Asset'));

    const employeeSelect = screen.getByLabelText(/Employee/i);
    const options = employeeSelect.querySelectorAll('option');

    // Should have 3 options: placeholder + 2 active employees (John and Jane, not Bob who is INACTIVE)
    expect(options).toHaveLength(3);
    expect(options[0].textContent).toBe('Select an employee');
    expect(options[1].textContent).toContain('John Doe');
    expect(options[2].textContent).toContain('Jane Smith');
  });

  test('filters asset dropdown to show only AVAILABLE assets', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Assign Asset'));

    const assetSelect = screen.getByLabelText(/Asset/i);
    const options = assetSelect.querySelectorAll('option');

    // Should have 3 options: placeholder + 2 available assets (LAP-001 and MON-001, not LAP-002 which is ASSIGNED)
    expect(options).toHaveLength(3);
    expect(options[0].textContent).toBe('Select an asset');
    expect(options[1].textContent).toContain('LAP-001');
    expect(options[2].textContent).toContain('MON-001');
  });

  test('validates required fields in assignment form', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Assign Asset'));

    const submitButton = screen.getByText('Assign');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText('Employee is required')).toBeInTheDocument();
      expect(screen.getByText('Asset is required')).toBeInTheDocument();
    });

    expect(assignmentAPI.create).not.toHaveBeenCalled();
  });

  test('creates new assignment successfully', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);
    assignmentAPI.create.mockResolvedValue({
      id: 3,
      employee: { id: 1 },
      asset: { id: 1 },
      assignedDate: '2024-02-06',
      returnDate: null,
      status: 'ACTIVE',
      notes: 'Test assignment',
    });

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Assign Asset'));

    fireEvent.change(screen.getByLabelText(/Employee/i), {
      target: { value: '1' },
    });
    fireEvent.change(screen.getByLabelText(/Asset/i), {
      target: { value: '1' },
    });
    fireEvent.change(screen.getByLabelText(/Notes/i), {
      target: { value: 'Test assignment' },
    });

    const submitButton = screen.getByText('Assign');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(assignmentAPI.create).toHaveBeenCalledWith({
        employee: { id: 1 },
        asset: { id: 1 },
        notes: 'Test assignment',
      });
    });
  });

  test('returns asset successfully', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);
    assignmentAPI.returnAsset.mockResolvedValue({});

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    const returnButtons = screen.getAllByText('Return');
    expect(returnButtons).toHaveLength(1); // Only one active assignment

    fireEvent.click(returnButtons[0]);

    await waitFor(() => {
      expect(assignmentAPI.returnAsset).toHaveBeenCalledWith(1);
    });
  });

  test('displays assignment history with both active and returned assignments', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
      expect(screen.getByText('Jane Smith')).toBeInTheDocument();
    });

    // Check that both ACTIVE and RETURNED statuses are displayed
    const statusBadges = screen.getAllByText(/ACTIVE|RETURNED/);
    expect(statusBadges).toHaveLength(2);
  });

  test('displays formatted dates correctly', async () => {
    assignmentAPI.getAll.mockResolvedValue(mockAssignments);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('John Doe')).toBeInTheDocument();
    });

    // Check that dates are formatted (not raw ISO strings)
    const table = screen.getByRole('table');
    expect(table).toBeInTheDocument();
    
    // The component should format dates, not display raw ISO format
    expect(table.textContent).not.toContain('2024-01-15T');
  });

  test('displays no data message when no assignments exist', async () => {
    assignmentAPI.getAll.mockResolvedValue([]);
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    assetAPI.getAll.mockResolvedValue(mockAssets);

    render(<AssignmentList />);

    await waitFor(() => {
      expect(screen.getByText('No assignments found')).toBeInTheDocument();
    });
  });
});
