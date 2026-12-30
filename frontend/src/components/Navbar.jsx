import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

const LINKS = {
  EMPLOYEE: [['/incidents/my', 'Mes incidents'], ['/incidents/new', 'Déclarer un incident']],
  TECHNICIAN: [['/incidents/assigned', 'Incidents affectés']],
  ADMIN: [['/admin/incidents', 'Incidents'], ['/admin/users', 'Utilisateurs']],
};

export default function Navbar() {
  const { user, logout } = useAuth();
  if (!user) return null;
  return (
    <header className="navbar">
      <span className="brand">Suivi des incidents</span>
      <nav>
        <NavLink to="/dashboard">Tableau de bord</NavLink>
        {(LINKS[user.role] ?? []).map(([to, label]) => (
          <NavLink key={to} to={to}>{label}</NavLink>
        ))}
        <NavLink to="/profile">Profil</NavLink>
      </nav>
      <div className="session">
        <span>{user.fullName} <small>{user.role}</small></span>
        <button className="secondary" onClick={logout}>Se déconnecter</button>
      </div>
    </header>
  );
}
