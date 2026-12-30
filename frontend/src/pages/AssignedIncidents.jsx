import Alert from '../components/Alert.jsx';
import IncidentTable from '../components/IncidentTable.jsx';
import { getAssignedIncidents } from '../services/incidentService.js';
import useLoad from '../useLoad.js';

export default function AssignedIncidents() {
  const { data, error } = useLoad(getAssignedIncidents);
  return (
    <>
      <h1>Incidents affectés</h1>
      <Alert>{error?.message}</Alert>
      {data && <section className="card"><IncidentTable incidents={data} showAuthor empty="Aucun incident ne vous est affecté." /></section>}
    </>
  );
}
