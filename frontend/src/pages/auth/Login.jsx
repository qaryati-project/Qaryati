
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useState } from 'react'
import './Login.css'

function Login() {
  const navigate = useNavigate()
  const location = useLocation()

  const from = location.state?.from

  const redirectTo =
    typeof from === 'string' &&
    /^\/villages(?:\/[^/?#\\]+)?(?:[?#]|$)/.test(from)
      ? from
      : '/'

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
      const response = await fetch('/api/v1/auth/login', {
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

      navigate(redirectTo, { replace: true })

    } catch (error) {
      setError(error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="login-page">

      <header className="login-header">
        <Link to="/" className="login-logo">
          <span className="login-logo-icon" aria-hidden="true">
            ⌂
          </span>
          Qaryati
        </Link>

        <span className="login-header-caption">
          Our Villages, Our Heritage
        </span>
      </header>

      <section className="login-content">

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

            {error && (
              <p
                role="alert"
                className="error-message"
              >
                {error}
              </p>
            )}

            {success && (
              <p
                role="status"
                className="success-message"
              >
                {success}
              </p>
            )}

            <button
              type="submit"
              disabled={loading}
            >
              {loading ? 'Signing in...' : 'Sign In'}
            </button>

          </form>

          <p className="login-register-link">
            Don't have an account?{' '}
            <Link to="/register">
              Create an account
            </Link>
          </p>

        </div>
      </section>

      <footer className="login-footer">
        Discover • Preserve • Connect
      </footer>

    </main>
  )
}

export default Login
