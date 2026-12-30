import api from './api.js';

export const getUsers = () => api.get('/api/admin/users').then((r) => r.data);
export const getStatistics = () => api.get('/api/admin/statistics').then((r) => r.data);
export const setUserEnabled = (id, enabled) =>
  api.put(`/api/admin/users/${id}/${enabled ? 'enable' : 'disable'}`).then((r) => r.data);
