import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import * as authService from '../services/authService.js';
import { SESSION_EXPIRED } from '../services/api.js';

const AuthContext = createContext(null);

export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(authService.getSession);
  const [notice, setNotice] = useState('');

  useEffect(() => {
    const onExpired = () => {
      setNotice('Votre session a expiré. Veuillez vous reconnecter.');
      setUser(null);
    };
    // Une connexion ou déconnexion dans un autre onglet s'applique aussi ici
    const onStorage = () => setUser(authService.getSession());
    window.addEventListener(SESSION_EXPIRED, onExpired);
    window.addEventListener('storage', onStorage);
    return () => {
      window.removeEventListener(SESSION_EXPIRED, onExpired);
      window.removeEventListener('storage', onStorage);
    };
  }, []);

  const login = useCallback(async (email, password) => {
    const session = await authService.login(email, password);
    setNotice('');
    setUser(session);
  }, []);

  const logout = useCallback(async () => {
    await authService.logout();
    setNotice('');
    setUser(null);
  }, []);

  const refreshUser = useCallback(() => setUser(authService.getSession()), []);

  const value = useMemo(
    () => ({ user, notice, setNotice, login, logout, refreshUser }),
    [user, notice, login, logout, refreshUser],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
