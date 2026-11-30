
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import ProtectedRoute from './pages/auth/ProtectedRoute'
import Villages from './pages/villages/Villages'
import VillageDetails from './pages/villages/VillageDetails'
import Home from './pages/home/Home'
import MainLayout from './components/MainLayout'

function App() {
  return (
    <BrowserRouter>
      <Routes>

        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route element={<MainLayout />}>

          <Route path="/" element={<Home />} />

          <Route
            path="/home"
            element={<Navigate to="/" replace />}
          />

          <Route element={<ProtectedRoute />}>

            <Route
              path="/villages"
              element={<Villages />}
            />

            <Route
              path="/villages/:id"
              element={<VillageDetails />}
            />

          </Route>

        </Route>

      </Routes>
    </BrowserRouter>
  )
}

export default App
