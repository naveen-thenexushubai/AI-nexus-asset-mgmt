import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import EmployeeList from './EmployeeList';
import { employeeAPI } from '../services/api';

// Mock the API
jest.mock('../services/api', () => ({
  employeeAPI: {
    getAll: jest.fn(),
    create: jest.fn(),
    update: jest.fn(),
    delete: jest.fn(),
  },
}));

describe('EmployeeList Component', () => {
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

  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('renders component and displays employees', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);

    render(<EmployeeList />);

    expect(screen.getByText('Loading employees...')).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
      expect(screen.getByText('Jane')).toBeInTheDocument();
      expect(screen.getByText('Bob')).toBeInTheDocument();
    });

    expect(employeeAPI.getAll).toHaveBeenCalledTimes(1);
  });

  test('opens add employee modal when Add Employee button is clicked', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
    });

    const addButton = screen.getByText('Add Employee');
    fireEvent.click(addButton);

    expect(screen.getByText('Add Employee', { selector: 'h3' })).toBeInTheDocument();
    expect(screen.getByLabelText(/First Name/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Last Name/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Email/i)).toBeInTheDocument();
  });

  test('validates required fields in form', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Add Employee'));

    const submitButton = screen.getByText('Create');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText('First name is required')).toBeInTheDocument();
      expect(screen.getByText('Last name is required')).toBeInTheDocument();
      expect(screen.getByText('Email is required')).toBeInTheDocument();
    });

    expect(employeeAPI.create).not.toHaveBeenCalled();
  });

  test('validates email format', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Add Employee'));

    const emailInput = screen.getByLabelText(/Email/i);
    fireEvent.change(emailInput, { target: { value: 'invalid-email' } });

    const submitButton = screen.getByText('Create');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText('Invalid email format')).toBeInTheDocument();
    });

    expect(employeeAPI.create).not.toHaveBeenCalled();
  });

  test('creates new employee successfully', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    employeeAPI.create.mockResolvedValue({
      id: 4,
      firstName: 'New',
      lastName: 'Employee',
      email: 'new.employee@company.com',
      department: 'Sales',
      designation: 'Sales Rep',
      status: 'ACTIVE',
    });

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByText('Add Employee'));

    fireEvent.change(screen.getByLabelText(/First Name/i), {
      target: { value: 'New' },
    });
    fireEvent.change(screen.getByLabelText(/Last Name/i), {
      target: { value: 'Employee' },
    });
    fireEvent.change(screen.getByLabelText(/Email/i), {
      target: { value: 'new.employee@company.com' },
    });
    fireEvent.change(screen.getByLabelText(/Department/i), {
      target: { value: 'Sales' },
    });
    fireEvent.change(screen.getByLabelText(/Designation/i), {
      target: { value: 'Sales Rep' },
    });
    fireEvent.change(screen.getByLabelText(/Joining Date/i), {
      target: { value: '2024-01-15' },
    });

    const submitButton = screen.getByText('Create');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(employeeAPI.create).toHaveBeenCalledWith({
        firstName: 'New',
        lastName: 'Employee',
        email: 'new.employee@company.com',
        department: 'Sales',
        designation: 'Sales Rep',
        joiningDate: '2024-01-15',
        status: 'ACTIVE',
      });
    });
  });

  test('updates existing employee successfully', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    employeeAPI.update.mockResolvedValue({
      ...mockEmployees[0],
      firstName: 'Updated',
    });

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
    });

    const editButtons = screen.getAllByText('Edit');
    fireEvent.click(editButtons[0]);

    await waitFor(() => {
      expect(screen.getByText('Edit Employee', { selector: 'h3' })).toBeInTheDocument();
    });

    const firstNameInput = screen.getByLabelText(/First Name/i);
    fireEvent.change(firstNameInput, { target: { value: 'Updated' } });

    const updateButton = screen.getByText('Update');
    fireEvent.click(updateButton);

    await waitFor(() => {
      expect(employeeAPI.update).toHaveBeenCalledWith(1, expect.objectContaining({
        firstName: 'Updated',
      }));
    });
  });

  test('deletes employee with confirmation', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);
    employeeAPI.delete.mockResolvedValue({});

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
    });

    const deleteButtons = screen.getAllByText('Delete');
    fireEvent.click(deleteButtons[0]);

    await waitFor(() => {
      expect(screen.getByText('Confirm Delete')).toBeInTheDocument();
    });

    const confirmButton = screen.getByText('Delete', { selector: '.btn-delete' });
    fireEvent.click(confirmButton);

    await waitFor(() => {
      expect(employeeAPI.delete).toHaveBeenCalledWith(1);
    });
  });

  test('filters employees by status', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
      expect(screen.getByText('Bob')).toBeInTheDocument();
    });

    const statusFilter = screen.getByLabelText(/Status:/i);
    fireEvent.change(statusFilter, { target: { value: 'ACTIVE' } });

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
      expect(screen.getByText('Jane')).toBeInTheDocument();
      expect(screen.queryByText('Bob')).not.toBeInTheDocument();
    });
  });

  test('filters employees by department', async () => {
    employeeAPI.getAll.mockResolvedValue(mockEmployees);

    render(<EmployeeList />);

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
    });

    const departmentFilter = screen.getByLabelText(/Department:/i);
    fireEvent.change(departmentFilter, { target: { value: 'Engineering' } });

    await waitFor(() => {
      expect(screen.getByText('John')).toBeInTheDocument();
      expect(screen.getByText('Bob')).toBeInTheDocument();
      expect(screen.queryByText('Jane')).not.toBeInTheDocument();
    });
  });
});
