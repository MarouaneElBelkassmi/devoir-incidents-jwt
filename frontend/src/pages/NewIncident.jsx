import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';
import { readError } from '../services/api.js';
import { createIncident } from '../services/incidentService.js';

const CATEGORIES = ['NETWORK', 'MALWARE', 'PHISHING', 'ACCESS', 'SOFTWARE', 'HARDWARE', 'DATA_LEAK', 'OTHER'];
const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];

const options = (values) => [
  <option key="" value="">Choisir…</option>,
  ...values.map((v) => <option key={v}>{v}</option>),
];

export default function NewIncident() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ title: '', description: '', category: '', priority: '' });
  const [error, setError] = useState({ message: '', errors: {} });
  const [busy, setBusy] = useState(false);

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    try {
      const incident = await createIncident({ ...form, category: form.category || null, priority: form.priority || null });
      navigate(`/incidents/${incident.id}`);
    } catch (err) {
      setError(readError(err));
      setBusy(false);
    }
  }

  return (
    <section className="card mid">
      <h1>Déclarer un incident</h1>
      <Alert>{error.message}</Alert>
      <form onSubmit={submit} noValidate>
        <Field label="Titre" name="title" maxLength={150} value={form.title} onChange={change} error={error.errors.title} />
        <Field label="Description" as="textarea" name="description" rows={5} maxLength={2000} value={form.description} onChange={change} error={error.errors.description} />
        <div className="row">
          <Field label="Catégorie" as="select" name="category" value={form.category} onChange={change} error={error.errors.category}>{options(CATEGORIES)}</Field>
          <Field label="Priorité" as="select" name="priority" value={form.priority} onChange={change} error={error.errors.priority}>{options(PRIORITIES)}</Field>
        </div>
        <button disabled={busy}>Déclarer l'incident</button>
      </form>
    </section>
  );
}
