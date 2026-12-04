import { useEffect, useState } from 'react'
import {
  getEconomicActivities,
  getPublicFacilities,
  getCulturalCharacteristics
} from '../../services/villageFeaturesService'

const sections = [
  {
    title: '🌿 Agriculture & Local Economy',
    description: 'Explore agricultural products, crops and local crafts.',
    fetchData: getEconomicActivities,
    typeField: 'activityType'
  },
  {
    title: '🏫 Public Facilities',
    description: 'Discover educational, healthcare and community facilities.',
    fetchData: getPublicFacilities,
    typeField: 'facilityType'
  },
  {
    title: '🏺 Culture & Traditions',
    description: 'Explore traditional food, crafts and local customs.',
    fetchData: getCulturalCharacteristics,
    typeField: 'characteristicType'
  }
]

function formatType(type) {
  return (type || '')
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, letter => letter.toUpperCase())
}

function FeatureSection({ villageId, section }) {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false

    async function loadData() {
      setLoading(true)
      setError('')
      setItems([])

      try {
        const data = await section.fetchData(villageId)

        if (!cancelled) {
          setItems(data)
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

    loadData()

    return () => {
      cancelled = true
    }
  }, [villageId, section])

  return (
    <section className="village-details-card">
      <h3>{section.title}</h3>

      <p>{section.description}</p>

      {loading ? (
        <p role="status">Loading information...</p>
      ) : error ? (
        <p role="alert">{error}</p>
      ) : items.length === 0 ? (
        <p>No information has been recorded for this village.</p>
      ) : (
        <div className="village-features-grid">
          {items.map(item => (
            <article
              className="village-feature-item"
              key={item.id}
            >
              <span className="village-feature-type">
                {formatType(item[section.typeField])}
              </span>

              <h4 lang="ar" dir="rtl">
                {item.nameAr}
              </h4>

              {item.nameEn && (
                <strong>{item.nameEn}</strong>
              )}

              {item.description && (
                <p>{item.description}</p>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  )
}

function VillageFeatures({ villageId }) {
  return (
    <>
      {sections.map(section => (
        <FeatureSection
          key={`${villageId}-${section.typeField}`}
          villageId={villageId}
          section={section}
        />
      ))}
    </>
  )
}

export default VillageFeatures