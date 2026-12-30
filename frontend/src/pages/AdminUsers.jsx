import { useState } from 'react';
import Alert from '../components/Alert.jsx';
import { formatDate } from '../format.js';
import { getUsers, setUserEnabled } from '../services/adminService.js';
import { readError } from '../services/api.js';
import useLoad from '../useLoad.js';

export default function AdminUsers() {
  const { data, error, reload } = useLoad(getUsers);
  const [actionError, setActionError] = useState('');

  async function toggle(user) {
    setActionError('');
    try {
      await setUserEnabled(user.id, !user.enabled);
      await reload();
    } catch (e) {
      setActionError(readError(e).message);
    }
  }

  return (
    <>
      <h1>Utilisateurs</h1>
      <Alert>{error?.message ?? actionError}</Alert>
      {data && (
        <section className="card table-wrap">
          <table>
            <thead><tr><th>N°</th><th>Nom</th><th>Email</th><th>Rôle</th><th>Créé le</th><th>État</th><th>Action</th></tr></thead>
            <tbody>
              {data.map((u) => (
                <tr key={u.id}>
                  <td>{u.id}</td><td>{u.fullName}</td><td>{u.email}</td><td>{u.role}</td>
                  <td className="nowrap">{formatDate(u.createdAt)}</td>
                  <td><span className={`badge ${u.enabled ? 'resolved' : 'critical'}`}>{u.enabled ? 'Actif' : 'Désactivé'}</span></td>
                  <td><button className="secondary" onClick={() => toggle(u)}>{u.enabled ? 'Désactiver' : 'Activer'}</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </>
  );
}
