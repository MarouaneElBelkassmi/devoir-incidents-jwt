import { useCallback, useState } from 'react';
import Alert from '../components/Alert.jsx';
import IncidentTable from '../components/IncidentTable.jsx';
import { getUsers } from '../services/adminService.js';
import { readError } from '../services/api.js';
import { assignIncident, getAllIncidents } from '../services/incidentService.js';
import useLoad from '../useLoad.js';

const loadAll = async () => {
  const [incidents, users] = await Promise.all([getAllIncidents(), getUsers()]);
  return { incidents, technicians: users.filter((u) => u.role === 'TECHNICIAN' && u.enabled) };
};

export default function AdminIncidents() {
  const { data, error, reload } = useLoad(loadAll);
  const [actionError, setActionError] = useState('');

  const assign = useCallback(async (incidentId, technicianId) => {
    setActionError('');
    try {
      await assignIncident(incidentId, technicianId);
      await reload();
    } catch (e) {
      setActionError(readError(e).message);
    }
  }, [reload]);

  const renderAction = (incident) =>
    ['RESOLVED', 'CLOSED'].includes(incident.status) ? '–' : (
      <select
        aria-label={`Technicien de l'incident ${incident.id}`}
        value={incident.assignedTo?.id ?? ''}
        onChange={(e) => assign(incident.id, e.target.value)}
      >
        <option value="" disabled>Affecter à…</option>
        {data.technicians.map((t) => <option key={t.id} value={t.id}>{t.fullName}</option>)}
      </select>
    );

  return (
    <>
      <h1>Tous les incidents</h1>
      <Alert>{error?.message ?? actionError}</Alert>
      {data && (
        <section className="card">
          <IncidentTable incidents={data.incidents} showAuthor empty="Aucun incident déclaré." renderAction={renderAction} />
        </section>
      )}
    </>
  );
}
