import React from 'react';
import { render, screen } from '@testing-library/react';
import '@testing-library/jest-dom';
import App from './App';

// Mock the components to avoid complex dependencies
jest.mock('./components/Dashboard', () => {
  return function Dashboard() {
    return <div>Dashboard Component</div>;
  };
});

jest.mock('./components/EmployeeList', () => {
  return function EmployeeList() {
    return <div>EmployeeList Component</div>;
  };
});

jest.mock('./components/AssetList', () => {
  return function AssetList() {
    return <div>AssetList Component</div>;
  };
});

jest.mock('./components/AssignmentList', () => {
  return function AssignmentList() {
    return <div>AssignmentList Component</div>;
  };
});

describe('App Component', () => {
  test('renders navigation and dashboard on root route', () => {
    render(<App />);
    
    // Check navigation is present
    expect(screen.getByText('Asset Management System')).toBeInTheDocument();
    expect(screen.getByText('Dashboard')).toBeInTheDocument();
    expect(screen.getByText('Employees')).toBeInTheDocument();
    expect(screen.getByText('Assets')).toBeInTheDocument();
    expect(screen.getByText('Assignments')).toBeInTheDocument();
    
    // Check dashboard component is rendered
    expect(screen.getByText('Dashboard Component')).toBeInTheDocument();
  });
});
