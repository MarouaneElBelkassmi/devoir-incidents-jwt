import { useCallback, useState } from 'react';
import { useParams } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import Badge from '../components/Badge.jsx';
import Field from '../components/Field.jsx';
import { formatDate } from '../format.js';
import { readError } from '../services/api.js';
import { addComment, changeStatus, getIncident } from '../services/incidentService.js';
import useLoad from '../useLoad.js';

export default function IncidentDetails() {
  const { id } = useParams();
  const { data, error, reload } = useLoad(useCallback(() => getIncident(id), [id]));
  const [note, setNote] = useState('');
  const [actionError, setActionError] = useState('');
  const [busy, setBusy] = useState(false);

  if (error) return <section className="card mid"><h1>Incident n° {id}</h1><Alert>{error.message}</Alert></section>;
  if (!data) return null;
  const { incident, history, comments, allowedStatuses, canComment } = data;

  async function run(action) {
    setBusy(true);
    setActionError('');
    try {
      await action();
      await reload();
    } catch (e) {
      setActionError(readError(e).message);
    } finally {
      setBusy(false);
    }
  }

  function submitNote(e) {
    e.preventDefault();
    run(async () => {
      await addComment(id, note);
      setNote('');
    });
  }

  return (
    <>
      <div className="page-title">
        <h1>N° {incident.id} – {incident.title}</h1>
        <Badge value={incident.status} />
      </div>
      <Alert>{actionError}</Alert>
      <div className="columns">
        <div>
          <section className="card">
            <p className="description">{incident.description}</p>
            <dl className="facts">
              <dt>Catégorie</dt><dd>{incident.category}</dd>
              <dt>Priorité</dt><dd><Badge value={incident.priority} /></dd>
              <dt>Déclaré par</dt><dd>{incident.createdBy.fullName}</dd>
              <dt>Technicien</dt><dd>{incident.assignedTo?.fullName ?? 'Non affecté'}</dd>
              <dt>Créé le</dt><dd>{formatDate(incident.createdAt)}</dd>
              <dt>Mis à jour le</dt><dd>{formatDate(incident.updatedAt)}</dd>
            </dl>
            {allowedStatuses.length > 0 && (
              <div className="actions">
                <span>Changer le statut :</span>
                {allowedStatuses.map((s) => (
                  <button key={s} disabled={busy} onClick={() => run(() => changeStatus(id, s))}>{s}</button>
                ))}
              </div>
            )}
          </section>

          <section className="card">
            <h2>Notes de traitement</h2>
            {comments.length === 0 && <p className="empty">Aucune note.</p>}
            {comments.map((c) => (
              <article key={c.id} className="note">
                <p>{c.content}</p>
                <small>{c.author}, {formatDate(c.createdAt)}</small>
              </article>
            ))}
            {canComment && (
              <form onSubmit={submitNote}>
                <Field label="Nouvelle note" as="textarea" rows={3} maxLength={1000} required value={note} onChange={(e) => setNote(e.target.value)} />
                <button disabled={busy || !note.trim()}>Ajouter la note</button>
              </form>
            )}
          </section>
        </div>

        <section className="card">
          <h2>Historique</h2>
          <ol className="history">
            {history.map((h, index) => (
              <li key={index}>
                <strong>{h.detail}</strong>
                <small>{formatDate(h.createdAt)}, {h.author}</small>
              </li>
            ))}
          </ol>
        </section>
      </div>
    </>
  );
}
