import axios from 'axios';
import { clearSession, getSession, saveSession } from './session.js';

export const SESSION_EXPIRED = 'session-expired';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8081',
  withCredentials: true, // envoie le cookie du refresh token à /auth
});

// Requête : ajoute automatiquement Authorization: Bearer <JWT>
api.interceptors.request.use((config) => {
  const session = getSession();
  if (session?.token && !config.url.startsWith('/auth/')) {
    config.headers.Authorization = `Bearer ${session.token}`;
  }
  return config;
});

// Plusieurs requêtes refusées en même temps partagent un seul renouvellement
let refreshing = null;
function refreshSession() {
  refreshing ??= api
    .post('/auth/refresh')
    .then(({ data }) => saveSession(data))
    .finally(() => {
      refreshing = null;
    });
  return refreshing;
}

// Réponse : sur 401, un renouvellement est tenté une fois, sinon la session est fermée
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const { config, response } = error;
    if (response?.status !== 401 || config.url.startsWith('/auth/')) {
      throw error;
    }
    if (!config.retried) {
      try {
        await refreshSession();
      } catch (refreshError) {
        // Une panne réseau ne doit pas déconnecter l'utilisateur
        if (refreshError.response?.status === 401) expireSession();
        throw error;
      }
      return api({ ...config, retried: true });
    }
    expireSession();
    throw error;
  },
);

function expireSession() {
  clearSession();
  window.dispatchEvent(new Event(SESSION_EXPIRED));
}

/** Transforme une erreur Axios en { message, errors } affichable. */
export function readError(error) {
  const data = error.response?.data;
  return {
    status: error.response?.status,
    message: data?.message ?? 'Le serveur est injoignable. Vérifiez que le backend est démarré.',
    errors: data?.errors ?? {},
  };
}

export default api;
