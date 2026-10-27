
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import ProtectedRoute from './pages/auth/ProtectedRoute'
import LogoutButton from './pages/auth/LogoutButton'
import Villages from './pages/villages/Villages'
import VillageDetails from './pages/villages/VillageDetails'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />

        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        {/* Protected routes */}
        <Route element={<ProtectedRoute />}>
        <Route path="/villages" element={<Villages />} />
        <Route path="/villages/:id" element={<VillageDetails />} />
          <Route
  path="/home"
  element={
    <div>
      <h1>Welcome to Qaryati!</h1>
      <LogoutButton />
    </div>
  }
/>
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

export default App
