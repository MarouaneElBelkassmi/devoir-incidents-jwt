import { useEffect, useState } from 'react';
import Alert from '../components/Alert.jsx';
import Field from '../components/Field.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { formatDate } from '../format.js';
import { readError } from '../services/api.js';
import { changePassword, getProfile, updateProfile } from '../services/authService.js';
import useLoad from '../useLoad.js';

const NO_RESULT = { type: 'error', message: '', errors: {} };
const EMPTY_PASSWORDS = { oldPassword: '', newPassword: '', confirmPassword: '' };

export default function Profile() {
  const { refreshUser } = useAuth();
  const { data: profile, error } = useLoad(getProfile);
  const [form, setForm] = useState({ fullName: '', email: '' });
  const [passwords, setPasswords] = useState(EMPTY_PASSWORDS);
  const [profileResult, setProfileResult] = useState(NO_RESULT);
  const [passwordResult, setPasswordResult] = useState(NO_RESULT);

  useEffect(() => {
    if (profile) setForm({ fullName: profile.fullName, email: profile.email });
  }, [profile]);

  const changeForm = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const changePasswords = (e) => setPasswords({ ...passwords, [e.target.name]: e.target.value });

  async function saveProfile(e) {
    e.preventDefault();
    try {
      const saved = await updateProfile(form);
      setForm({ fullName: saved.fullName, email: saved.email });
      refreshUser();
      setProfileResult({ ...NO_RESULT, type: 'success', message: 'Profil enregistré.' });
    } catch (err) {
      setProfileResult({ type: 'error', ...readError(err) });
    }
  }

  async function savePassword(e) {
    e.preventDefault();
    try {
      await changePassword(passwords);
      setPasswords(EMPTY_PASSWORDS);
      setPasswordResult({ ...NO_RESULT, type: 'success', message: 'Mot de passe modifié.' });
    } catch (err) {
      setPasswordResult({ type: 'error', ...readError(err) });
    }
  }

  if (error) return <Alert>{error.message}</Alert>;
  if (!profile) return null;

  return (
    <>
      <h1>Mon profil</h1>
      <div className="columns even">
        <section className="card">
          <h2>Informations</h2>
          <p className="muted">Rôle : {profile.role}. Compte créé le {formatDate(profile.createdAt)}.</p>
          <Alert type={profileResult.type}>{profileResult.message}</Alert>
          <form onSubmit={saveProfile} noValidate>
            <Field label="Nom complet" name="fullName" autoComplete="name" value={form.fullName} onChange={changeForm} error={profileResult.errors.fullName} />
            <Field label="Email" name="email" type="email" autoComplete="email" value={form.email} onChange={changeForm} error={profileResult.errors.email} />
            <button>Enregistrer le profil</button>
          </form>
        </section>
        <section className="card">
          <h2>Mot de passe</h2>
          <p className="muted">Les autres sessions ouvertes devront se reconnecter.</p>
          <Alert type={passwordResult.type}>{passwordResult.message}</Alert>
          <form onSubmit={savePassword} noValidate>
            <Field label="Ancien mot de passe" name="oldPassword" type="password" autoComplete="current-password" value={passwords.oldPassword} onChange={changePasswords} error={passwordResult.errors.oldPassword} />
            <Field label="Nouveau mot de passe" name="newPassword" type="password" autoComplete="new-password" value={passwords.newPassword} onChange={changePasswords} error={passwordResult.errors.newPassword} />
            <Field label="Confirmation du nouveau mot de passe" name="confirmPassword" type="password" autoComplete="new-password" value={passwords.confirmPassword} onChange={changePasswords} error={passwordResult.errors.confirmPassword} />
            <button>Changer le mot de passe</button>
          </form>
        </section>
      </div>
    </>
  );
}
