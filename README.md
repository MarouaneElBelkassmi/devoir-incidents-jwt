# Suivi des incidents (Spring Security JWT + React)

Application de déclaration et de suivi d'incidents informatiques, avec trois rôles.
Devoir du module « Sécurité des systèmes distribués », Marouane EL BELKASSMI, filière CCN.

## Prérequis

Java 21, Maven 3.9 et Node.js 20.19 ou plus récent.

## Lancer le backend

```powershell
cd backend
mvn spring-boot:run
```

Au démarrage, la base H2 en mémoire est créée avec un administrateur et deux techniciens.
Les données sont perdues à l'arrêt.

## Lancer React

```powershell
cd frontend
npm install
npm run dev
```

Ouvrir ensuite http://localhost:5173.

## Ports

| Application | Port | Pour le changer |
|---|---|---|
| Backend | 8081 | variable `SERVER_PORT`, puis `VITE_API_URL` dans `frontend/.env` |
| Frontend | 5173 | `vite.config.js`, puis variable `FRONTEND_URL` du backend (CORS) |

Le port 8080 n'est pas utilisé, car il est souvent déjà occupé.

## Comptes de test

| Rôle | Email | Mot de passe |
|---|---|---|
| ADMIN | admin@incidents.ma | Admin@2026 |
| TECHNICIAN | tech.a@incidents.ma | Tech@2026 |
| TECHNICIAN | tech.b@incidents.ma | Tech@2026 |
| EMPLOYEE | à créer sur la page « Créer un compte » | 8 caractères minimum |

Ces comptes servent uniquement à la démonstration. `SEED_ENABLED=false` les désactive.

## Rôles

- **EMPLOYEE** : déclare des incidents, consulte les siens et leur historique.
- **TECHNICIAN** : consulte les incidents qui lui sont affectés, change leur statut, ajoute des notes.
- **ADMIN** : consulte tous les incidents, les affecte, les clôture, active ou désactive les comptes, voit les statistiques.

## Endpoints principaux

| Méthode | URL | Accès |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | public |
| POST | `/auth/refresh`, `/auth/logout` | cookie du refresh token |
| GET, PUT | `/api/profile` | connecté |
| PUT | `/api/profile/password` | connecté |
| POST | `/api/incidents` | EMPLOYEE |
| GET | `/api/incidents/my` | EMPLOYEE |
| GET | `/api/incidents/{id}` | auteur, technicien affecté, ADMIN |
| GET | `/api/incidents/assigned` | TECHNICIAN |
| PUT | `/api/incidents/{id}/status` | technicien affecté, ADMIN |
| POST | `/api/incidents/{id}/comments` | technicien affecté |
| GET | `/api/incidents` | ADMIN |
| PUT | `/api/incidents/{id}/assign/{technicianId}` | ADMIN |
| GET | `/api/admin/users`, `/api/admin/statistics` | ADMIN |
| PUT | `/api/admin/users/{id}/enable`, `/disable` | ADMIN |

## Fonctionnalités

- Inscription, connexion, déconnexion, mots de passe hachés avec BCrypt
- JWT de 5 minutes, refresh token de 7 jours à usage unique dans un cookie HttpOnly
- Renouvellement automatique dans Axios, message lorsque la session a expiré
- Contrôle des rôles et du propriétaire côté backend, routes protégées côté React
- Affectation, changement de statut, notes, historique, tableaux de bord par rôle
- Modification du profil et du mot de passe, validation des données, erreurs JSON uniformes

## Configuration utile

| Variable | Défaut | Rôle |
|---|---|---|
| `JWT_SECRET` | aléatoire à chaque démarrage | clé de signature en Base64, 32 octets minimum |
| `JWT_ACCESS_EXPIRATION` | `5m` | durée du JWT |
| `JWT_REFRESH_EXPIRATION` | `7d` | durée du refresh token |
| `COOKIE_SECURE` | `false` | à mettre à `true` en HTTPS |

## Tests

```powershell
cd backend
mvn verify
```

Le dossier `bruno/` est une collection [Bruno](https://www.usebruno.com) avec les 9 tests de sécurité du sujet :
ouvrir ce dossier dans Bruno, choisir l'environnement « Local » et lancer le runner.
Le test du JWT expiré attend la vraie fin de vie du token. Pour ne pas attendre 5 minutes,
démarrer le backend avec `JWT_ACCESS_EXPIRATION=60s`.
