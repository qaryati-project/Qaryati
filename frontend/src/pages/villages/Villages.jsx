
import './Villages.css'
import { useEffect, useState } from 'react'
import { getVillages } from '../../services/villageService'



function Villages() {
  const [villages, setVillages] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [governorate, setGovernorate] = useState('')


useEffect(() => {
  let cancelled = false

  async function loadVillages() {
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

<div className="villages-search">
  <input
    type="text"
    placeholder="Search for a village..."
    value={search}
    onChange={(e) => setSearch(e.target.value)}
    aria-label="Search villages"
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
      onClick={() => {
        setSearch('')
        setGovernorate('')
      }}
    >
      ↺ Clear Filters
    </button>
  </div>
)}

</div>


{loading && (
  <div className="villages-loading" role="status">
    <div className="villages-spinner" aria-hidden="true"></div>
    <p>Searching for Palestinian villages...</p>
  </div>
)}

      {error && <p role="alert">{error}</p>}

      {!loading && !error && villages.length === 0 && (
  <div className="villages-empty">
    <span className="villages-empty-icon">🏘️</span>
   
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
    ? 'Try a different village name or clear your search to explore all villages.'
    : governorate
      ? 'Try selecting another governorate or choose All Governorates to explore more villages.'
      : 'Our Palestinian villages will appear here soon.'}
</p>


  </div>
)}

    


{!loading && !error && villages.length > 0 && (
  <section className="villages-grid" aria-label="Village results">
    {villages.map((village) => (
      <article key={village.id} className="village-card">
        <div className="village-card-icon" aria-hidden="true">
          🏡
        </div>

        <h2 lang="ar" dir="rtl">{village.nameAr}</h2>

        <p className="village-card-english">
          {village.nameEn}
        </p>

        <div className="village-card-footer">
          <span className="village-governorate">
            📍 {village.governorate}
          </span>
        </div>
      </article>
    ))}
  </section>
)}



    </main>
  )
}

export default Villages
