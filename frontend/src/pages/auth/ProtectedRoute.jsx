
import { useEffect, useState } from 'react'
import { Navigate, Outlet, useLocation } from 'react-router-dom'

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
  const location = useLocation()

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

    const timeout = setTimeout(() => {
      sessionStorage.removeItem('token')
      setExpired(true)
    }, Math.max(0, remainingTime))

    return () => clearTimeout(timeout)
  }, [expiration, expired])

  if (expired) {
    return (
      <Navigate
        to="/login"
        replace
        state={{
          from: location.pathname + location.search + location.hash,
        }}
      />
    )
  }

  return <Outlet />
}

export default ProtectedRoute
