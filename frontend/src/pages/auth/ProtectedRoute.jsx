
import { useEffect, useState } from 'react'
import { Navigate, Outlet, useNavigate } from 'react-router-dom'

function getTokenExpiration() {
  const token = sessionStorage.getItem('token')

  if (!token) return null

  try {
    const payload = JSON.parse(
      atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))
    )

    if (typeof payload.exp !== 'number') return null

    return payload.exp * 1000
  } catch {
    return null
  }
}

function ProtectedRoute() {
  const navigate = useNavigate()
  const [expiration] = useState(getTokenExpiration)
  const [expired, setExpired] = useState(
    () => !expiration || Date.now() >= expiration
  )

  useEffect(() => {
    if (expired) {
      sessionStorage.removeItem('token')
      return
    }

    const remainingTime = expiration - Date.now()

    if (remainingTime <= 0) {
      sessionStorage.removeItem('token')
      navigate('/login', { replace: true })
      return
    }

    const timeout = setTimeout(() => {
      sessionStorage.removeItem('token')
      setExpired(true)
      navigate('/login', { replace: true })
    }, remainingTime)

    return () => clearTimeout(timeout)
  }, [expiration, expired, navigate])

  if (expired) {
    return <Navigate to="/login" replace />
  }

  return <Outlet />
}

export default ProtectedRoute
