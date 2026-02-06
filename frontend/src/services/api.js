import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Handle 401 Unauthorized - redirect to login
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    
    const errorMessage = error.response?.data?.message || 
                        error.response?.data?.error || 
                        error.message || 
                        'An unexpected error occurred';
    
    const customError = {
      message: errorMessage,
      status: error.response?.status,
      data: error.response?.data,
    };
    
    return Promise.reject(customError);
  }
);

// Helper function to handle API calls with consistent error handling
const handleApiCall = async (apiCall) => {
  try {
    const response = await apiCall();
    return response.data;
  } catch (error) {
    throw error;
  }
};

export const employeeAPI = {
  getAll: () => handleApiCall(() => apiClient.get('/employees')),
  getById: (id) => handleApiCall(() => apiClient.get(`/employees/${id}`)),
  create: (data) => handleApiCall(() => apiClient.post('/employees', data)),
  update: (id, data) => handleApiCall(() => apiClient.put(`/employees/${id}`, data)),
  delete: (id) => handleApiCall(() => apiClient.delete(`/employees/${id}`)),
};

export const assetAPI = {
  getAll: () => handleApiCall(() => apiClient.get('/assets')),
  getById: (id) => handleApiCall(() => apiClient.get(`/assets/${id}`)),
  create: (data) => handleApiCall(() => apiClient.post('/assets', data)),
  update: (id, data) => handleApiCall(() => apiClient.put(`/assets/${id}`, data)),
  delete: (id) => handleApiCall(() => apiClient.delete(`/assets/${id}`)),
};

export const assignmentAPI = {
  getAll: () => handleApiCall(() => apiClient.get('/assignments')),
  create: (data) => handleApiCall(() => apiClient.post('/assignments', data)),
  returnAsset: (id) => handleApiCall(() => apiClient.put(`/assignments/${id}/return`)),
  getByEmployee: (id) => handleApiCall(() => apiClient.get(`/assignments/employee/${id}`)),
};

export default apiClient;
