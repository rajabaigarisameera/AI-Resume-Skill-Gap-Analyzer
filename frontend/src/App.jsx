import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import Login from './pages/Login'
import Register from './pages/Register'
import Layout from './components/Layout'
import Home from './pages/Home'
import Dashboard from './pages/Dashboard'
import Roadmap from './pages/Roadmap'
import Progress from './pages/Progress'
import Interview from './pages/Interview'
import History from './pages/History'
import Profile from './pages/Profile'

function ProtectedRoute({ children }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" />
  return children
}

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route
            path="/"
            element={
              <ProtectedRoute>
                <Layout />
              </ProtectedRoute>
            }
          >
            <Route index element={<Home />} />
            <Route path="dashboard/:analysisId" element={<Dashboard />} />
            <Route path="dashboard" element={<Navigate to="/history" replace />} />
            <Route path="roadmap/:analysisId" element={<Roadmap />} />
            <Route path="roadmap" element={<Navigate to="/history" replace />} />
            <Route path="progress/:analysisId" element={<Progress />} />
            <Route path="progress" element={<Navigate to="/history" replace />} />
            <Route path="interview" element={<Interview />} />
            <Route path="history" element={<History />} />
            <Route path="profile" element={<Profile />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App
