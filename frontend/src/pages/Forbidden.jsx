import { Link } from 'react-router-dom';

export default function Forbidden() {
  return (
    <section className="card narrow">
      <h1>Accès interdit</h1>
      <p>Votre rôle ne permet pas d'ouvrir cette page.</p>
      <Link className="button" to="/dashboard">Retour au tableau de bord</Link>
    </section>
  );
}
