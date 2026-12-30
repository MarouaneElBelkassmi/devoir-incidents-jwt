import { Link } from 'react-router-dom';
import { formatDate } from '../format.js';
import Badge from './Badge.jsx';

/** renderAction ajoute une dernière colonne (affectation côté administrateur). */
export default function IncidentTable({ incidents, showAuthor, empty, renderAction }) {
  if (incidents.length === 0) return <p className="empty">{empty}</p>;
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>N°</th><th>Titre</th><th>Catégorie</th><th>Priorité</th><th>Statut</th>
            {showAuthor && <th>Déclaré par</th>}
            <th>Technicien</th><th>Créé le</th>
            {renderAction && <th>Affectation</th>}
          </tr>
        </thead>
        <tbody>
          {incidents.map((i) => (
            <tr key={i.id}>
              <td>{i.id}</td>
              <td><Link to={`/incidents/${i.id}`}>{i.title}</Link></td>
              <td>{i.category}</td>
              <td><Badge value={i.priority} /></td>
              <td><Badge value={i.status} /></td>
              {showAuthor && <td>{i.createdBy.fullName}</td>}
              <td>{i.assignedTo?.fullName ?? '–'}</td>
              <td className="nowrap">{formatDate(i.createdAt)}</td>
              {renderAction && <td>{renderAction(i)}</td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
