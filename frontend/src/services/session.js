// Seul l'access token (5 min) est lisible en JavaScript.
// Le refresh token est dans un cookie HttpOnly géré par le navigateur.
const KEY = 'session';

export function getSession() {
  try {
    return JSON.parse(localStorage.getItem(KEY));
  } catch {
    return null;
  }
}

export function saveSession({ token, role, fullName }) {
  const session = { token, role, fullName };
  localStorage.setItem(KEY, JSON.stringify(session));
  return session;
}

export const clearSession = () => localStorage.removeItem(KEY);
