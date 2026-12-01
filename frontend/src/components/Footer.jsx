
import { Link } from 'react-router-dom'
import './Footer.css'

function Footer() {
  return (
    <footer className="q-footer" id="contact">

      <div className="q-footer-inner">

        <div className="q-footer-brand">

          <Link to="/" className="q-footer-logo">

            <svg viewBox="0 0 65 48" aria-hidden="true">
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

            <div>
              <strong>Qaryati</strong>
              <span>Palestinian Villages Portal</span>
            </div>

          </Link>

          <p>
            Discover our villages. Preserve our heritage.
            Connect with our roots.
          </p>

        </div>

        <div className="q-footer-section">

          <h3>Quick Links</h3>

          <Link to="/">Home</Link>
          <Link to="/villages">Villages</Link>
          <a href="/#about">About Project</a>
          <Link to="/login">Login</Link>
          <Link to="/register">Register</Link>

        </div>

        <div className="q-footer-section">

          <h3>Discover Palestine</h3>

          <span>Village History</span>
          <span>Cultural Heritage</span>
          <span>Historical Landmarks</span>
          <span>Photos & Maps</span>

        </div>

        <div className="q-footer-section">

          <h3>Contact Us</h3>

          <p>
            A digital platform dedicated to preserving
            Palestinian heritage and village stories.
          </p>

          <span>Developed as part of the Advanced Software Engineering course.</span>

        </div>

      </div>

      <div className="q-footer-bottom">
        <p>
          © {new Date().getFullYear()} Qaryati.
          All rights reserved.
        </p>

        <span>
          Discover · Preserve · Connect
        </span>
      </div>

    </footer>
  )
}

export default Footer
