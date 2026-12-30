import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { readError } from '../services/api.js';
import { register } from '../services/authService.js';

export default function Register() {
  const { user, setNotice } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '' });
  const [error, setError] = useState({ message: '', errors: {} });
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/dashboard" replace />;

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await register(form);
      setNotice('Compte créé. Vous pouvez vous connecter.');
      navigate('/login');
    } catch (err) {
      setError(readError(err));
      setBusy(false);
    }
  }

  return (
    <section className="card narrow">
      <h1>Créer un compte</h1>
      <p className="muted">Tout nouveau compte reçoit le rôle EMPLOYEE.</p>
      <Alert>{error.message}</Alert>
      <form onSubmit={submit} noValidate>
        <Field label="Nom complet" name="fullName" autoComplete="name" value={form.fullName} onChange={change} error={error.errors.fullName} />
        <Field label="Email" name="email" type="email" autoComplete="username" value={form.email} onChange={change} error={error.errors.email} />
        <Field label="Mot de passe (8 caractères minimum)" name="password" type="password" autoComplete="new-password" value={form.password} onChange={change} error={error.errors.password} />
        <button disabled={busy}>Créer le compte</button>
      </form>
      <p>Déjà inscrit ? <Link to="/login">Se connecter</Link></p>
    </section>
  );
}
