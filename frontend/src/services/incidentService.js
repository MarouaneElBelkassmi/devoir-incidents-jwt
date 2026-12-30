import api from './api.js';

const data = (response) => response.data;

export const getMyIncidents = () => api.get('/api/incidents/my').then(data);
export const getAssignedIncidents = () => api.get('/api/incidents/assigned').then(data);
export const getAllIncidents = () => api.get('/api/incidents').then(data);
export const getIncident = (id) => api.get(`/api/incidents/${id}`).then(data);
export const createIncident = (form) => api.post('/api/incidents', form).then(data);
export const changeStatus = (id, status) => api.put(`/api/incidents/${id}/status`, { status }).then(data);
export const assignIncident = (id, technicianId) => api.put(`/api/incidents/${id}/assign/${technicianId}`).then(data);
export const addComment = (id, content) => api.post(`/api/incidents/${id}/comments`, { content }).then(data);
