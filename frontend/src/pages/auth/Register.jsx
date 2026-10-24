
import { Link } from 'react-router-dom'
import { useState } from 'react'
import './Login.css'

function Register() {
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccess('')

    if (password !== confirmPassword) {
      setError('Passwords do not match')
      return
    }

    if (password.length < 8) {
      setError('Password must be at least 8 characters')
      return
    }

    setLoading(true)

    try {
      const response = await fetch('/api/auth/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          username,
          email,
          password,
        }),
      })

      if (!response.ok) {
        if (response.status === 409) {
          throw new Error('Username or email already exists')
        }

        throw new Error('Registration failed. Please try again.')
      }

      setSuccess('Account created successfully!')
      setUsername('')
      setEmail('')
      setPassword('')
      setConfirmPassword('')
    } catch (error) {
      setError(error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="login-page register-page">

      {/* Header */}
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

        {/* Left side */}
        <div className="login-brand">
          <span className="login-eyebrow">
            BE PART OF OUR STORY
          </span>

          <h1>Join Qaryati</h1>
          <h2>Discover. Preserve. Connect.</h2>

          <p>
            Be part of a community that celebrates our villages,
            shares their stories, and preserves our heritage
            for future generations.
          </p>
        </div>

        {/* Registration card */}
        <div className="login-container">

          <div className="login-card-heading">
            <span className="login-card-eyebrow">
              GET STARTED
            </span>

            <h1>Create an Account</h1>

            <p>
              Join Qaryati and start exploring our heritage.
            </p>
          </div>

          <form onSubmit={handleSubmit}>

            <div className="login-field">
              <label htmlFor="register-username">
                Username
              </label>
              <input
                id="register-username"
                type="text"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                placeholder="Choose a username"
                autoComplete="username"
                required
              />
            </div>

            <div className="login-field">
              <label htmlFor="register-email">
                Email
              </label>
              <input
                id="register-email"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                placeholder="Enter your email"
                autoComplete="email"
                required
              />
            </div>

            <div className="login-field">
              <label htmlFor="register-password">
                Password
              </label>
              <input
                id="register-password"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                placeholder="Create a password"
                autoComplete="new-password"
                minLength={8}
                required
              />
            </div>

            <div className="login-field">
              <label htmlFor="register-confirm-password">
                Confirm Password
              </label>
              <input
                id="register-confirm-password"
                type="password"
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                placeholder="Confirm your password"
                autoComplete="new-password"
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
              {loading ? 'Creating account...' : 'Create Account'}
            </button>

          </form>

          <p className="login-register-link">
            Already have an account?{' '}
            <Link to="/login">Sign In</Link>
          </p>

        </div>
      </section>

      <footer className="login-footer">
        Discover • Preserve • Connect
      </footer>

    </main>
  )
}

export default Register
