import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { readError } from '../services/api.js';

export default function Login() {
  const { user, notice, login } = useAuth();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/dashboard" replace />;

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      await login(form.email, form.password);
    } catch (err) {
      setError(readError(err).message);
      setBusy(false);
    }
  }

  return (
    <section className="card narrow">
      <h1>Connexion</h1>
      <p className="muted">Déclarez et suivez les incidents informatiques.</p>
      {!error && <Alert type="info">{notice}</Alert>}
      <Alert>{error}</Alert>
      <form onSubmit={submit}>
        <Field label="Email" name="email" type="email" autoComplete="username" required value={form.email} onChange={change} />
        <Field label="Mot de passe" name="password" type="password" autoComplete="current-password" required value={form.password} onChange={change} />
        <button disabled={busy}>Se connecter</button>
      </form>
      <p>Pas encore de compte ? <Link to="/register">Créer un compte</Link></p>
    </section>
  );
}
