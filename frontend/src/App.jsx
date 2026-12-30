import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import RoleRoute from './components/RoleRoute.jsx';
import AdminIncidents from './pages/AdminIncidents.jsx';
import AdminUsers from './pages/AdminUsers.jsx';
import AssignedIncidents from './pages/AssignedIncidents.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Forbidden from './pages/Forbidden.jsx';
import IncidentDetails from './pages/IncidentDetails.jsx';
import Login from './pages/Login.jsx';
import MyIncidents from './pages/MyIncidents.jsx';
import NewIncident from './pages/NewIncident.jsx';
import Profile from './pages/Profile.jsx';
import Register from './pages/Register.jsx';

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route element={<ProtectedRoute />}>
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/profile" element={<Profile />} />
            <Route path="/incidents/:id" element={<IncidentDetails />} />
            <Route path="/forbidden" element={<Forbidden />} />

            <Route element={<RoleRoute roles={['EMPLOYEE']} />}>
              <Route path="/incidents/my" element={<MyIncidents />} />
              <Route path="/incidents/new" element={<NewIncident />} />
            </Route>
            <Route element={<RoleRoute roles={['TECHNICIAN']} />}>
              <Route path="/incidents/assigned" element={<AssignedIncidents />} />
            </Route>
            <Route element={<RoleRoute roles={['ADMIN']} />}>
              <Route path="/admin/users" element={<AdminUsers />} />
              <Route path="/admin/incidents" element={<AdminIncidents />} />
            </Route>
          </Route>

          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </main>
    </>
  );
}
