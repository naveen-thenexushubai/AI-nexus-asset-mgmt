import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Navigation.css';

function Navigation() {
  const { user, logout, isAdmin } = useAuth();

  return (
    <nav className="navigation">
      <div className="nav-container">
        <div className="nav-brand">
          <h1>Ai Nexus Asset Management</h1>
        </div>
        <ul className="nav-links">
          <li>
            <NavLink to="/" end className={({ isActive }) => isActive ? 'active' : ''}>
              Dashboard
            </NavLink>
          </li>
          <li>
            <NavLink to="/employees" className={({ isActive }) => isActive ? 'active' : ''}>
              Employees
            </NavLink>
          </li>
          <li>
            <NavLink to="/assets" className={({ isActive }) => isActive ? 'active' : ''}>
              Assets
            </NavLink>
          </li>
          <li>
            <NavLink to="/assignments" className={({ isActive }) => isActive ? 'active' : ''}>
              Assignments
            </NavLink>
          </li>
        </ul>
        <div className="nav-user">
          <span className="user-info">
            <span className="user-name">{user?.fullName}</span>
            <span className={`user-role ${isAdmin() ? 'admin' : 'user'}`}>
              {user?.role}
            </span>
          </span>
          <button onClick={logout} className="logout-button">
            Logout
          </button>
        </div>
      </div>
    </nav>
  );
}

export default Navigation;
