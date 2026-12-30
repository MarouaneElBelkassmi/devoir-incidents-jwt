import { Link } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import IncidentTable from '../components/IncidentTable.jsx';
import { getMyIncidents } from '../services/incidentService.js';
import useLoad from '../useLoad.js';

export default function MyIncidents() {
  const { data, error } = useLoad(getMyIncidents);
  return (
    <>
      <div className="page-title">
        <h1>Mes incidents</h1>
        <Link className="button" to="/incidents/new">Déclarer un incident</Link>
      </div>
      <Alert>{error?.message}</Alert>
      {data && <section className="card"><IncidentTable incidents={data} empty="Vous n'avez déclaré aucun incident." /></section>}
    </>
  );
}
