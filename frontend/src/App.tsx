import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { LoginPage } from './pages/LoginPage'
import { AuthCallbackPage } from './pages/AuthCallbackPage'
import { ServerListPage } from './pages/ServerListPage'
import { DashboardPage } from './pages/DashboardPage'
import { ViolationsPage } from './pages/ViolationsPage'
import { SettingsPage } from './pages/SettingsPage'

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const token = localStorage.getItem('sentinel_jwt')
  return token ? <>{children}</> : <Navigate to="/login" replace />
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/auth/callback" element={<AuthCallbackPage />} />
        <Route path="/servers" element={<PrivateRoute><ServerListPage /></PrivateRoute>} />
        <Route path="/dashboard/:serverId" element={<PrivateRoute><DashboardPage /></PrivateRoute>} />
        <Route path="/dashboard/:serverId/violations" element={<PrivateRoute><ViolationsPage /></PrivateRoute>} />
        <Route path="/dashboard/:serverId/settings" element={<PrivateRoute><SettingsPage /></PrivateRoute>} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
