
import { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import LogoutButton from '../pages/auth/LogoutButton'
import './Navbar.css'

function Navbar() {
  const navigate = useNavigate()
  const [search, setSearch] = useState('')
  const token = sessionStorage.getItem('token')

  function handleSearch(event) {
    event.preventDefault()

    const params = new URLSearchParams({
      name: search.trim(),
    })

    navigate(`/villages?${params.toString()}`)
  }

  return (
    <header className="q-navbar">
      <div className="q-navbar-inner">

        <Link to="/" className="q-logo">
          <svg
            viewBox="0 0 65 48"
            className="q-logo-icon"
            aria-hidden="true"
          >
            <g fill="currentColor">
              <path d="M17 35V19L27 11L37 19V35Z" />
              <path d="M39 35V13L47 5L55 13V35Z" />
              <path d="M5 40Q30 25 62 40Q35 32 5 43Z" />
            </g>

            <g fill="#193525">
              <rect x="24" y="23" width="6" height="12" />
              <rect x="44" y="20" width="6" height="15" />
            </g>

            <path
              d="M3 10Q5 28 23 39"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
            />
          </svg>

          <div className="q-logo-text">
            <strong>Qaryati</strong>
            <span>Palestinian Villages Portal</span>
          </div>
        </Link>

        <nav className="q-nav-links" aria-label="Main navigation">
          <NavLink to="/" end>Home</NavLink>
          <NavLink to="/villages">Villages</NavLink>
          <a href="/#about">About</a>
          <a href="/#contact">Contact</a>
        </nav>

        <div className="q-nav-actions">

          <form className="q-nav-search" onSubmit={handleSearch}>
            <svg
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              aria-hidden="true"
            >
              <circle cx="10" cy="10" r="6" />
              <path d="M15 15L21 21" />
            </svg>

            <input
              type="search"
              placeholder="Search for a village..."
              aria-label="Search for a village"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </form>

          {token ? (
            <LogoutButton />
          ) : (
            <>
              <Link to="/login" className="q-login-btn">
                Login
              </Link>

              <Link to="/register" className="q-register-btn">
                Register
              </Link>
            </>
          )}

        </div>
      </div>
    </header>
  )
}

export default Navbar
