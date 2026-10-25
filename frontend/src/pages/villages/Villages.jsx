import { useEffect, useState } from 'react'
import { getVillages } from '../../services/villageService'

function Villages() {
  const [villages, setVillages] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadVillages() {
      try {
        const data = await getVillages()
        setVillages(data.content || [])
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    loadVillages()
  }, [])

  return (
    <main>
      <h1>Explore Palestinian Villages</h1>
      <p>Discover the names and heritage of our villages.</p>

      {loading && <p>Loading villages...</p>}

      {error && <p role="alert">{error}</p>}

      {!loading && !error && villages.length === 0 && (
        <p>No villages found.</p>
      )}

      {!loading && !error && villages.map((village) => (
        <article key={village.id}>
          <h2>{village.nameAr}</h2>
          <p>English name: {village.nameEn}</p>
          <p>Governorate: {village.governorate}</p>
        </article>
      ))}
    </main>
  )
}

export default Villages
