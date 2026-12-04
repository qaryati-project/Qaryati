import './Villages.css'
import { useEffect, useState } from 'react'
import { getVillages } from '../../services/villageService'
import { Link, useSearchParams } from 'react-router-dom'

function VillageImage({ village }) {
  const [imageError, setImageError] = useState(false)

  const villageImages = {
    403: '/images/sebastia.png',
    404: '/images/battir.jpg'
  }

  const image = villageImages[Number(village.id)]

  if (image && !imageError) {
    return (
      <img
        src={image}
        alt={`${village.nameEn}, Palestine`}
        className="village-card-image"
        onError={() => setImageError(true)}
      />
    )
  }

  return (
    <div className="village-card-icon" aria-hidden="true">
      🏡
    </div>
  )
}

function Villages() {
  const [villages, setVillages] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [searchParams, setSearchParams] = useSearchParams()

  const search = searchParams.get('name') || ''
  const governorate = searchParams.get('governorate') || ''

  function updateFilter(key, value) {
    setSearchParams((previous) => {
      const params = new URLSearchParams(previous)

      if (value) {
        params.set(key, value)
      } else {
        params.delete(key)
      }

      return params
    }, { replace: true })
  }

  function setSearch(value) {
    updateFilter('name', value)
  }

  function setGovernorate(value) {
    updateFilter('governorate', value)
  }

  useEffect(() => {
    let cancelled = false

    async function loadVillages() {
      setLoading(true)
      setError('')

      try {
        const data = await getVillages({
          name: search,
          governorate: governorate,
        })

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

    const timer = setTimeout(() => {
      loadVillages()
    }, 400)

    return () => {
      cancelled = true
      clearTimeout(timer)
    }
  }, [search, governorate])

  return (
    <main className="villages-page">

      <header className="villages-hero">

        <span className="villages-hero-badge">
          🌿 Discover Palestine
        </span>

        <h1>
          Explore <span>Palestinian Villages</span>
        </h1>

        <p>
          Every village has a story worth telling.
          Discover the beauty, history, and heritage of Palestine.
        </p>

        <div className="villages-hero-decoration">
          <span>✦</span>
          <span>🌿</span>
          <span>✦</span>
        </div>

      </header>

      <div className="villages-controls">

        <div className="villages-search">

          <label htmlFor="village-search">
            🔍 Search Villages
          </label>

          <div className="villages-search-field">

            <input
              id="village-search"
              type="text"
              placeholder="Search for a village..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />

            {search && (
              <button
                type="button"
                className="villages-clear-btn"
                onClick={() => setSearch('')}
                aria-label="Clear search"
              >
                ✕
              </button>
            )}

          </div>

        </div>

        <div className="villages-filter">

          <label htmlFor="governorate-filter">
            📍 Filter by Governorate
          </label>

          <select
            id="governorate-filter"
            value={governorate}
            onChange={(e) => setGovernorate(e.target.value)}
          >
            <option value="">All Governorates</option>
            <option value="Nablus">Nablus</option>
            <option value="Jenin">Jenin</option>
            <option value="Tulkarm">Tulkarm</option>
            <option value="Qalqilya">Qalqilya</option>
            <option value="Ramallah">Ramallah</option>
            <option value="Jerusalem">Jerusalem</option>
            <option value="Bethlehem">Bethlehem</option>
            <option value="Hebron">Hebron</option>
            <option value="Jericho">Jericho</option>
            <option value="Salfit">Salfit</option>
            <option value="Tubas">Tubas</option>
          </select>

          {(search || governorate) && (
            <div className="villages-reset">

              <button
                type="button"
                className="villages-reset-btn"
                onClick={() =>
                  setSearchParams({}, { replace: true })
                }
              >
                ↺ Clear Filters
              </button>

            </div>
          )}

        </div>

      </div>

      {loading && (
        <div className="villages-loading" role="status">

          <div
            className="villages-spinner"
            aria-hidden="true"
          ></div>

          <p>Searching for Palestinian villages...</p>

        </div>
      )}

      {error && (
        <p role="alert">{error}</p>
      )}

      {!loading && !error && villages.length === 0 && (
        <div className="villages-empty">

          <span className="villages-empty-icon">
            🏘️
          </span>

          <h2>
            {search.trim() && governorate
              ? `No results for "${search}" in ${governorate}`
              : search.trim()
                ? 'No villages match your search'
                : governorate
                  ? `No villages found in ${governorate}`
                  : 'No villages available yet'}
          </h2>

          <p>
            {search.trim()
              ? 'Try a different village name or clear your search to explore more villages.'
              : governorate
                ? 'Try selecting another governorate or choose All Governorates to explore all villages.'
                : 'Our Palestinian villages will appear here soon.'}
          </p>

        </div>
      )}

      {!loading && !error && villages.length > 0 && (
        <section
          className="villages-grid"
          aria-label="Village results"
        >

          {villages.map((village) => (
            <article
              key={village.id}
              className="village-card"
            >

              <VillageImage village={village} />

              <h2 lang="ar" dir="rtl">
                {village.nameAr}
              </h2>

              <p className="village-card-english">
                {village.nameEn}
              </p>

              <div className="village-card-footer">

                <span className="village-governorate">
                  📍 {village.governorate}
                </span>

                <Link
                  to={`/villages/${village.id}`}
                  className="village-view-btn"
                >
                  View Details →
                </Link>

              </div>

            </article>
          ))}

        </section>
      )}

    </main>
  )
}

export default Villages