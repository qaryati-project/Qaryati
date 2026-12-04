import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getVillages } from '../../services/villageService'
import './Home.css'

const features = [
  {
    icon: 'map',
    title: 'Explore Our Villages',
    description: 'Discover Palestinian villages, their locations, landscapes, and unique stories.',
  },
  {
    icon: 'book',
    title: 'Preserve Our Heritage',
    description: 'Explore the history, traditions, and cultural identity of our villages.',
  },
  {
    icon: 'people',
    title: 'Connect With Our Roots',
    description: 'Build a deeper connection with Palestine and its rich heritage.',
  },
]

const villageImages = {
  sebastia: '/images/sebastia.png',
  battir: '/images/battir.jpg',
}

function FeatureIcon({ type }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.5"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      {type === 'map' && (
        <>
          <path d="M12 22s7-7 7-13a7 7 0 1 0-14 0c0 6 7 13 7 13Z" />
          <circle cx="12" cy="9" r="2.5" />
        </>
      )}

      {type === 'book' && (
        <>
          <path d="M12 5v16M12 5C9 2 5 2 2 3v16c4-1 7-1 10 2M12 5c3-3 7-3 10-2v16c-4-1-7-1-10 2" />
        </>
      )}

      {type === 'people' && (
        <>
          <circle cx="9" cy="7" r="3" />
          <path d="M2 21v-3a7 7 0 0 1 14 0v3M17 4a3 3 0 0 1 0 6M18 13a5 5 0 0 1 4 5v3" />
        </>
      )}
    </svg>
  )
}

function FeaturedVillage({ village }) {
  const [imageError, setImageError] = useState(false)

  const villageName = village.nameEn?.trim().toLowerCase()
  const image = villageImages[villageName]

  return (
    <article className="qh-village-card">

      {image && !imageError ? (
        <img
          src={image}
          alt={village.nameEn}
          onError={() => setImageError(true)}
        />
      ) : (
        <div className="qh-village-placeholder">
          <FeatureIcon type="map" />
        </div>
      )}

      <div className="qh-village-content">

        <span className="qh-location">
          {village.governorate}
        </span>

        <h3>{village.nameEn}</h3>

        <p lang="ar" dir="rtl">
          {village.nameAr}
        </p>

        <Link
          to={`/villages/${village.id}`}
          className="qh-village-link"
        >
          View Details &rarr;
        </Link>

      </div>
    </article>
  )
}

function Home() {
  const token = sessionStorage.getItem('token')

  const [villages, setVillages] = useState([])
  const [loading, setLoading] = useState(Boolean(token))
  const [error, setError] = useState('')
  const [aboutImageError, setAboutImageError] = useState(false)

  useEffect(() => {
    if (!token) return

    let cancelled = false

    async function loadFeaturedVillages() {
      try {
        const data = await getVillages({ size: 3 })

        if (!cancelled) {
          setVillages(data.content || [])
        }
      } catch (err) {
        if (!cancelled) {
          setError(err.message)
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    loadFeaturedVillages()

    return () => {
      cancelled = true
    }
  }, [token])

  return (
    <div className="q-home">

      <main>

        <section
          className="qh-hero"
          style={{
            backgroundImage: 'url(/images/village-bg.png)',
          }}
        >
          <div className="qh-hero-overlay" />

          <div className="qh-hero-content">

            <span className="qh-eyebrow">
              OUR VILLAGES, OUR HERITAGE
            </span>

            <h1>
              Discover Palestine,
              <br />
              <span>One Village at a Time.</span>
            </h1>

            <p>
              Explore the beauty, history, and stories of
              Palestinian villages. Discover our roots
              and preserve our heritage for future generations.
            </p>

            <div className="qh-hero-actions">

              <Link to="/villages" className="qh-primary-btn">
                Explore Villages &rarr;
              </Link>

              <a href="#about" className="qh-outline-btn">
                Learn More
              </a>

            </div>

          </div>
        </section>

        <section className="qh-features">

          {features.map((feature) => (
            <article
              className="qh-feature"
              key={feature.title}
            >
              <div className="qh-feature-icon">
                <FeatureIcon type={feature.icon} />
              </div>

              <div>
                <h3>{feature.title}</h3>
                <p>{feature.description}</p>
              </div>
            </article>
          ))}

        </section>

        <section className="qh-featured">

          <div className="qh-section-heading">

            <span className="qh-section-label">
              DISCOVER OUR ROOTS
            </span>

            <h2>Featured Villages</h2>

            <p>
              Every village has a story worth telling.
            </p>

          </div>

          {!token && (
            <div className="qh-empty">
              <FeatureIcon type="map" />

              <h3>Discover Palestinian Villages</h3>

              <p>
                Sign in to explore village information,
                history, landmarks, photos, and maps.
              </p>

              <Link to="/login" className="qh-primary-btn">
                Sign In to Explore
              </Link>
            </div>
          )}

          {token && loading && (
            <p role="status">Loading villages...</p>
          )}

          {token && error && (
            <p role="alert">{error}</p>
          )}

          {token && !loading && !error && villages.length === 0 && (
            <p>No villages available yet.</p>
          )}

          {token && !loading && !error && villages.length > 0 && (
            <div className="qh-villages-grid">
              {villages.map((village) => (
                <FeaturedVillage
                  key={village.id}
                  village={village}
                />
              ))}
            </div>
          )}

          <Link to="/villages" className="qh-all-villages">
            View All Villages &rarr;
          </Link>

        </section>

        <section className="qh-about" id="about">

          <div className="qh-about-image">
            <img
              src={
                aboutImageError
                  ? '/images/sebastia-ruins.jpg'
                  : '/images/about-village.jpg'
              }
              alt={
                aboutImageError
                  ? 'Historical heritage of Sebastia'
                  : 'Palestinian village heritage'
              }
              onError={() => setAboutImageError(true)}
              loading="lazy"
            />
          </div>

          <div className="qh-about-content">

            <span className="qh-section-label">
              OUR STORY
            </span>

            <h2>About Qaryati</h2>

            <p>
              Qaryati is a digital platform dedicated to
              documenting Palestinian villages and preserving
              their history, culture, and heritage.
            </p>

            <p>
              Our goal is to bring village information together
              in one accessible place, helping people discover
              Palestine and connect with their roots.
            </p>

            <div className="qh-about-values">
              <span>Preserving Heritage</span>
              <span>Sharing Knowledge</span>
              <span>Connecting Generations</span>
            </div>

            <Link to="/villages" className="qh-primary-btn">
              Start Exploring &rarr;
            </Link>

          </div>
        </section>

      </main>

    </div>
  )
}

export default Home