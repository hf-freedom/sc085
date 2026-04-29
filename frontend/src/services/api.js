import axios from 'axios';

const API_BASE_URL = 'http://localhost:8002/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);

export const houseSourceApi = {
  list: () => api.get('/houses'),
  get: (id) => api.get(`/houses/${id}`),
  create: (data) => api.post('/houses', data),
  update: (id, data) => api.put(`/houses/${id}`, data),
  delete: (id) => api.delete(`/houses/${id}`),
  updateStatus: (id, status) => api.put(`/houses/${id}/status?status=${status}`),
};

export const customerApi = {
  list: () => api.get('/customers'),
  get: (id) => api.get(`/customers/${id}`),
  create: (data) => api.post('/customers', data),
  update: (id, data) => api.put(`/customers/${id}`, data),
  delete: (id) => api.delete(`/customers/${id}`),
  updateStatus: (id, status) => api.put(`/customers/${id}/status?status=${status}`),
  getByAgent: (agentId) => api.get(`/customers/agent/${agentId}`),
};

export const agentApi = {
  list: () => api.get('/agents'),
  get: (id) => api.get(`/agents/${id}`),
  create: (data) => api.post('/agents', data),
  update: (id, data) => api.put(`/agents/${id}`, data),
  delete: (id) => api.delete(`/agents/${id}`),
  updateStatus: (id, status) => api.put(`/agents/${id}/status?status=${status}`),
};

export const showingApi = {
  list: () => api.get('/showings'),
  get: (id) => api.get(`/showings/${id}`),
  schedule: (data) => api.post('/showings/schedule', data),
  confirm: (id) => api.put(`/showings/${id}/confirm`),
  start: (id) => api.put(`/showings/${id}/start`),
  complete: (id, data) => api.put(`/showings/${id}/complete`, data),
  cancel: (id, data) => api.put(`/showings/${id}/cancel`, data),
  getByAgent: (agentId) => api.get(`/showings/agent/${agentId}`),
  getByCustomer: (customerId) => api.get(`/showings/customer/${customerId}`),
  getByHouse: (houseSourceId) => api.get(`/showings/house/${houseSourceId}`),
};

export const intentMoneyApi = {
  list: () => api.get('/intent-money'),
  get: (id) => api.get(`/intent-money/${id}`),
  pay: (data) => api.post('/intent-money/pay', data),
  convert: (id, data) => api.put(`/intent-money/${id}/convert`, data),
  customerBreach: (id, data) => api.put(`/intent-money/${id}/customer-breach`, data),
  ownerBreach: (id, data) => api.put(`/intent-money/${id}/owner-breach`, data),
  unlock: (id) => api.put(`/intent-money/${id}/unlock`),
  getByHouse: (houseSourceId) => api.get(`/intent-money/house/${houseSourceId}`),
  getByCustomer: (customerId) => api.get(`/intent-money/customer/${customerId}`),
};

export const contractApi = {
  list: () => api.get('/contracts'),
  get: (id) => api.get(`/contracts/${id}`),
  create: (data) => api.post('/contracts/create', data),
  activate: (id) => api.put(`/contracts/${id}/activate`),
  complete: (id) => api.put(`/contracts/${id}/complete`),
  customerBreach: (id, data) => api.put(`/contracts/${id}/customer-breach`, data),
  ownerBreach: (id, data) => api.put(`/contracts/${id}/owner-breach`, data),
  terminate: (id, data) => api.put(`/contracts/${id}/terminate`, data),
  getByCustomer: (customerId) => api.get(`/contracts/customer/${customerId}`),
  getByHouse: (houseSourceId) => api.get(`/contracts/house/${houseSourceId}`),
};

export const commissionApi = {
  list: () => api.get('/commissions'),
  get: (id) => api.get(`/commissions/${id}`),
  calculate: (contractId) => api.post(`/commissions/calculate/${contractId}`),
  approve: (id) => api.put(`/commissions/${id}/approve`),
  pay: (id) => api.put(`/commissions/${id}/pay`),
  getByContract: (contractId) => api.get(`/commissions/contract/${contractId}`),
  getSplitsByCommission: (commissionId) => api.get(`/commissions/${commissionId}/splits`),
  getSplitsByAgent: (agentId) => api.get(`/commissions/agent/${agentId}/splits`),
  customSplit: (commissionId, data) => api.post(`/commissions/${commissionId}/custom-split`, data),
};

export const reportApi = {
  getMonthly: (year, month) => api.get(`/reports/monthly?year=${year}&month=${month}`),
  getCurrent: () => api.get('/reports/current'),
};

export default api;
