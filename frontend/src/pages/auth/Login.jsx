import { Link, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import './Login.css'

function Login() {
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const handleSubmit = async (event) => {
    event.preventDefault()

    setError('')
    setSuccess('')
    setLoading(true)

    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          username,
          password,
        }),
      })

      if (!response.ok) {
        if (response.status === 401) {
          throw new Error('Invalid username or password')
        }

        throw new Error('Login failed. Please try again.')
      }

      const token = await response.text()

      sessionStorage.setItem('token', token)

      setSuccess('Login successful!')
      setPassword('')
      navigate('/home', { replace: true })

    } catch (error) {
      setError(error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">

      {/* Left side: Qaryati branding */}
      <div className="login-brand">
        <h1>Qaryati</h1>
        <p>Our Villages, Our Identity</p>
      </div>

      {/* Right side: Login form */}
      <div className="login-container">
        <h1>Welcome to Qaryati</h1>
        <p>Sign in to your account</p>

        <form onSubmit={handleSubmit}>
          <div>
            <label htmlFor="username">Username</label>
            <input
              id="username"
              type="text"
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              placeholder="Enter your username"
              autoComplete="username"
              required
            />
          </div>

          <div>
            <label htmlFor="password">Password</label>
            <input
              id="password"
              type="password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="Enter your password"
              autoComplete="current-password"
              required
            />
          </div>

          {error && (
            <p role="alert" className="error-message">
              {error}
            </p>
          )}

          {success && (
            <p role="status" className="success-message">
              {success}
            </p>
          )}

          <button type="submit" disabled={loading}>
            {loading ? 'Logging in...' : 'Login'}
          </button>
        </form>

       <p>
  Don't have an account?{' '}
  <Link to="/register">Register</Link>
      </p>
      </div>

    </div>
  )
}

export default Login
