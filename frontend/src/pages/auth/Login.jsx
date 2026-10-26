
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

    navigate('/villages', { replace: true })
    } catch (error) {
      setError(error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="login-page">

      {/* Qaryati header */}
      <header className="login-header">
        <Link to="/login" className="login-logo">
          <span className="login-logo-icon" aria-hidden="true">
            ⌂
          </span>
          Qaryati
        </Link>

        <span className="login-header-caption">
          Our Villages, Our Heritage
        </span>
      </header>

      {/* Main content */}
      <section className="login-content">

        {/* Left side: Qaryati branding */}
        <div className="login-brand">
          <span className="login-eyebrow">
            WELCOME TO QARYATI
          </span>

          <h1>Explore Our Villages</h1>

          <h2>Preserve Our Heritage</h2>

          <p>
            Discover the stories, traditions, and beauty of
            our villages. Every village has a story worth sharing.
          </p>
        </div>

        {/* Right side: Login form */}
        <div className="login-container">

          <div className="login-card-heading">
            <span className="login-card-eyebrow">
              WELCOME BACK
            </span>

            <h1>Sign In</h1>

            <p>
              Log in to your account to continue exploring.
            </p>
          </div>

          <form onSubmit={handleSubmit}>

            {/* Username */}
            <div className="login-field">
              <label htmlFor="username">
                Username
              </label>

              <input
                id="username"
                type="text"
                value={username}
                onChange={(event) =>
                  setUsername(event.target.value)
                }
                placeholder="Enter your username"
                autoComplete="username"
                required
              />
            </div>

            {/* Password */}
            <div className="login-field">
              <label htmlFor="password">
                Password
              </label>

              <input
                id="password"
                type="password"
                value={password}
                onChange={(event) =>
                  setPassword(event.target.value)
                }
                placeholder="Enter your password"
                autoComplete="current-password"
                required
              />
            </div>

            {/* Error message */}
            {error && (
              <p
                role="alert"
                className="error-message"
              >
                {error}
              </p>
            )}

            {/* Success message */}
            {success && (
              <p
                role="status"
                className="success-message"
              >
                {success}
              </p>
            )}

            {/* Login button */}
            <button
              type="submit"
              disabled={loading}
            >
              {loading ? 'Signing in...' : 'Sign In'}
            </button>

          </form>

          {/* Register link */}
          <p className="login-register-link">
            Don't have an account?{' '}
            <Link to="/register">
              Create an account
            </Link>
          </p>

        </div>
      </section>

      {/* Footer */}
      <footer className="login-footer">
        Discover • Preserve • Connect
      </footer>

    </main>
  )
}

export default Login
