import { useEffect, useState } from 'react'
import PopulationChart from './PopulationChart'
import {
  getHistoryEvents,
  getLandmarks,
  getPopulationHistory,
  getVillageHistory,
} from '../../services/part4Service'

const LANDMARK_LABELS = {
  HERITAGE_SITE: 'Heritage site',
  ARCHAEOLOGICAL_SITE: 'Archaeological site',
  TRADITIONAL_BUILDING: 'Traditional building',
  SPRING: 'Spring',
  RELIGIOUS_SITE: 'Religious site',
  VIEWPOINT: 'Viewpoint',
  OTHER: 'Other',
}

const STATUS_LABELS = {
  VERIFIED: 'Verified',
  UNVERIFIED: 'Unverified',
  DISPUTED: 'Disputed',
}

const SEBASTIA_LANDMARK_IMAGES = {
  'Roman Colonnaded Street': '/images/sebastia-columns.jpg?v=2',
  'Roman Theater': '/images/sebastia-theater.jpg',
  'Hellenistic Tower': '/images/sebastia-tower.jpg',
  'Roman Forum and Basilica': '/images/sebastia-forum.jpg',
  'Dar Al-Kayed': '/images/sebastia-kayed.jpg',
  'Nabi Yahya Mosque': '/images/sebastia-mosque.jpg',
  'Temple of Augustus': '/images/sebastia-temple.jpg',
}

const BATTIR_LANDMARK_IMAGES = {
  'Historic Agricultural Terraces': '/images/battir-terraces.jpg',
  'Ancient Irrigation Pool': '/images/battir-pool.jpg',
  'Battir Natural Springs': '/images/battir-spring.jpg',
}

function getLandmarkImage(villageId, landmark) {
  if (Number(villageId) === 403) {
    return SEBASTIA_LANDMARK_IMAGES[landmark.nameEn] || null
  }

  if (Number(villageId) === 404) {
    return BATTIR_LANDMARK_IMAGES[landmark.nameEn] || null
  }

  return null
}

function formatYear(year) {
  return year < 0 ? `${Math.abs(year)} BCE` : String(year)
}

function formatPeriod(startYear, endYear) {
  if (endYear == null || endYear === startYear) {
    return formatYear(startYear)
  }

  return `${formatYear(startYear)} – ${formatYear(endYear)}`
}

function settle(result, fallback) {
  return result.status === 'fulfilled'
    ? { data: result.value ?? fallback, error: '' }
    : { data: fallback, error: result.reason.message }
}

function SourceLine({ source }) {
  if (!source) return null

  return (
    <p className="heritage-source">
      Source: {source.title}
      {source.publicationYear ? ` (${source.publicationYear})` : ''}
    </p>
  )
}

function VillageHeritage({ villageId }) {
  const [sections, setSections] = useState(null)

  useEffect(() => {
    let cancelled = false

    async function load() {
      const [population, history, events, landmarks] =
        await Promise.allSettled([
          getPopulationHistory(villageId),
          getVillageHistory(villageId),
          getHistoryEvents(villageId),
          getLandmarks(villageId),
        ])

      if (!cancelled) {
        setSections({
          population: settle(population, []),
          history: settle(history, null),
          events: settle(events, []),
          landmarks: settle(landmarks, []),
        })
      }
    }

    load()

    return () => {
      cancelled = true
    }
  }, [villageId])

  if (sections === null) {
    return (
      <section className="village-details-card">
        <p role="status">
          Loading history, landmarks and population...
        </p>
      </section>
    )
  }

  const populationRecords = [...sections.population.data].sort(
    (a, b) => b.referenceYear - a.referenceYear
  )

  return (
    <>
      <section className="village-details-card">
        <h3>📜 Historical Overview</h3>

        {sections.history.error ? (
          <p role="alert">{sections.history.error}</p>
        ) : sections.history.data === null ? (
          <p>No historical overview has been added yet.</p>
        ) : (
          <>
            {sections.history.data.overview
              .split(/\n{2,}/)
              .map((paragraph, index) => (
                <p key={index}>{paragraph}</p>
              ))}

            <SourceLine source={sections.history.data.source} />
          </>
        )}
      </section>

      <section className="village-details-card">
        <h3>🕰️ Historical Timeline</h3>

        {sections.events.error ? (
          <p role="alert">{sections.events.error}</p>
        ) : sections.events.data.length === 0 ? (
          <p>No historical events have been added yet.</p>
        ) : (
          <ol className="heritage-timeline">
            {sections.events.data.map((event) => (
              <li key={event.id}>
                <span className="heritage-timeline-period">
                  {formatPeriod(event.startYear, event.endYear)}
                </span>

                <strong>{event.title}</strong>

                {event.description && (
                  <p>{event.description}</p>
                )}

                <SourceLine source={event.source} />
              </li>
            ))}
          </ol>
        )}
      </section>

      <section className="village-details-card">
        <h3>🏛️ Landmarks</h3>

        {sections.landmarks.error ? (
          <p role="alert">{sections.landmarks.error}</p>
        ) : sections.landmarks.data.length === 0 ? (
          <p>No landmarks have been added yet.</p>
        ) : (
          <div className="heritage-landmarks-grid">

            {sections.landmarks.data.map((landmark) => {
              const image = getLandmarkImage(villageId, landmark)

              return (
                <article
                  className="heritage-landmark-card"
                  key={landmark.id}
                >
                  {image ? (
                    <img
                      src={image}
                      alt={landmark.nameEn || landmark.nameAr}
                      className="heritage-landmark-image"
                      loading="lazy"
                    />
                  ) : (
                    <div
                      className="heritage-landmark-placeholder"
                      aria-hidden="true"
                    >
                      🏛️
                    </div>
                  )}

                  <div className="heritage-landmark-body">

                    <span className="heritage-landmark-type">
                      {LANDMARK_LABELS[landmark.landmarkType] ||
                        landmark.landmarkType}
                    </span>

                    <h4>
                      {landmark.nameEn || landmark.nameAr}
                    </h4>

                    {landmark.nameEn && landmark.nameAr && (
                      <p lang="ar" dir="rtl">
                        {landmark.nameAr}
                      </p>
                    )}

                    {landmark.description && (
                      <p>{landmark.description}</p>
                    )}

                    <SourceLine source={landmark.source} />

                  </div>
                </article>
              )
            })}

          </div>
        )}
      </section>

      <section className="village-details-card">
        <h3>👥 Population History</h3>

        {sections.population.error ? (
          <p role="alert">{sections.population.error}</p>
        ) : populationRecords.length === 0 ? (
          <p>No population records have been added yet.</p>
        ) : (
          <>
            <PopulationChart records={populationRecords} />

            <div className="heritage-table-wrapper">
              <table className="heritage-table">

                <thead>
                  <tr>
                    <th>Year</th>
                    <th>Population</th>
                    <th>Status</th>
                    <th>Source</th>
                  </tr>
                </thead>

                <tbody>
                  {populationRecords.map((record) => (
                    <tr key={record.id}>
                      <td>{record.referenceYear}</td>

                      <td>
                        {record.population.toLocaleString('en-US')}
                      </td>

                      <td>
                        <span
                          className={`heritage-status heritage-status-${record.status.toLowerCase()}`}
                        >
                          {STATUS_LABELS[record.status] ||
                            record.status}
                        </span>
                      </td>

                      <td>
                        {record.source ? record.source.title : '—'}
                      </td>
                    </tr>
                  ))}
                </tbody>

              </table>
            </div>
          </>
        )}
      </section>
    </>
  )
}

export default VillageHeritage