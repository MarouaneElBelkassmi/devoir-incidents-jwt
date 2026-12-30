import { Link } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import IncidentTable from '../components/IncidentTable.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { getStatistics } from '../services/adminService.js';
import { getAssignedIncidents, getMyIncidents } from '../services/incidentService.js';
import useLoad from '../useLoad.js';

const count = (list, test) => list.filter(test).length;

const VIEWS = {
  EMPLOYEE: {
    load: getMyIncidents,
    stats: (list) => [
      ['Mes incidents', list.length],
      ['OPEN', count(list, (i) => i.status === 'OPEN')],
      ['IN_PROGRESS', count(list, (i) => i.status === 'IN_PROGRESS')],
      ['RESOLVED ou CLOSED', count(list, (i) => ['RESOLVED', 'CLOSED'].includes(i.status))],
    ],
    title: 'Mes derniers incidents',
    empty: "Vous n'avez déclaré aucun incident.",
  },
  TECHNICIAN: {
    load: getAssignedIncidents,
    stats: (list) => [
      ['Incidents affectés', list.length],
      ['Critiques', count(list, (i) => i.priority === 'CRITICAL')],
      ['En cours', count(list, (i) => i.status === 'IN_PROGRESS')],
      ['Résolus', count(list, (i) => i.status === 'RESOLVED')],
    ],
    title: 'Derniers incidents affectés',
    empty: 'Aucun incident ne vous est affecté.',
  },
  ADMIN: {
    load: getStatistics,
    stats: (s) => [
      ['Utilisateurs', s.totalUsers],
      ['Employés', s.employees],
      ['Techniciens', s.technicians],
      ['Incidents', s.totalIncidents],
      ['OPEN', s.open],
      ['IN_PROGRESS', s.inProgress],
      ['CLOSED', s.closed],
    ],
  },
};

export default function Dashboard() {
  const { user } = useAuth();
  // key : recharge les données si un autre compte se connecte dans un autre onglet
  return <DashboardView key={user.role + user.fullName} user={user} view={VIEWS[user.role]} />;
}

function DashboardView({ user, view }) {
  const { data, error } = useLoad(view.load);
  return (
    <>
      <div className="page-title">
        <h1>Bonjour {user.fullName}</h1>
        {user.role === 'EMPLOYEE' && <Link className="button" to="/incidents/new">Déclarer un incident</Link>}
      </div>
      <Alert>{error?.message}</Alert>
      {data && (
        <>
          <dl className="stats">
            {view.stats(data).map(([label, value]) => (
              <div key={label}><dt>{label}</dt><dd>{value}</dd></div>
            ))}
          </dl>
          {view.title && (
            <section className="card">
              <h2>{view.title}</h2>
              <IncidentTable incidents={data.slice(0, 5)} showAuthor={user.role === 'TECHNICIAN'} empty={view.empty} />
            </section>
          )}
        </>
      )}
    </>
  );
}
