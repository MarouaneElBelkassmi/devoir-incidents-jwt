import api from './api.js';
import { clearSession, getSession, saveSession } from './session.js';

export { getSession };

export async function login(email, password) {
  const { data } = await api.post('/auth/login', { email, password });
  return saveSession(data);
}

export const register = (form) => api.post('/auth/register', form);

export async function logout() {
  try {
    await api.post('/auth/logout'); // révoque le refresh token côté serveur
  } finally {
    clearSession();
  }
}

export const getProfile = () => api.get('/api/profile').then((r) => r.data);

export async function updateProfile(form) {
  const { data } = await api.put('/api/profile', form);
  saveSession({ token: data.token, role: data.profile.role, fullName: data.profile.fullName });
  return data.profile;
}

export const changePassword = (form) => api.put('/api/profile/password', form);
