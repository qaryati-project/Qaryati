import './VillageDetails.css'
import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getVillageById, getNearbyPlaces } from '../../services/villageService'
import VillageHeritage from './VillageHeritage'
import VillageFeatures from './VillageFeatures'

const sebastiaInfo = {
  images: [
    '/images/sebastia.png',
    '/images/sebastia-columns.jpg?v=2',
    '/images/sebastia-theater.jpg',
    '/images/sebastia-ruins.jpg'
  ]
}

const battirInfo = {
  images: [
    '/images/battir.jpg',
    '/images/battir-terraces.jpg',
    '/images/battir-landscape.jpg',
    '/images/battir-railway.jpg'
  ]
}

function VillageDetails() {
  const { id } = useParams()

  const [village, setVillage] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [selectedImage, setSelectedImage] = useState(null)
  const [nearbyPlaces, setNearbyPlaces] = useState([])
const [nearbyLoading, setNearbyLoading] = useState(true)
const [nearbyError, setNearbyError] = useState('')

useEffect(() => {
  let cancelled = false

  async function loadNearbyPlaces() {
    setNearbyLoading(true)
    setNearbyError('')
    setNearbyPlaces([])

    try {
      const data = await getNearbyPlaces(id)

      if (!cancelled) {
        setNearbyPlaces(data)
      }
    } catch (err) {
      if (!cancelled) {
        setNearbyError(err.message)
      }
    } finally {
      if (!cancelled) {
        setNearbyLoading(false)
      }
    }
  }

  loadNearbyPlaces()

  return () => {
    cancelled = true
  }
}, [id])


  const isSebastia = Number(id) === 403
  const isBattir = Number(id) === 404

  const galleryImages = isSebastia ? sebastiaInfo.images : isBattir ? battirInfo.images : []

  useEffect(() => {
    setSelectedImage(null)
  }, [id])

  useEffect(() => {
  if (selectedImage === null || galleryImages.length === 0) return

  function handleKeyDown(event) {
    if (event.key === 'Escape') {
      setSelectedImage(null)
    }

    if (event.key === 'ArrowRight') {
      setSelectedImage((current) =>
        (current + 1) % galleryImages.length
      )
    }

    if (event.key === 'ArrowLeft') {
      setSelectedImage((current) =>
        (current - 1 + galleryImages.length) % galleryImages.length
      )
    }
  }

  window.addEventListener('keydown', handleKeyDown)

  return () => {
    window.removeEventListener('keydown', handleKeyDown)
  }
}, [selectedImage, galleryImages.length])

function showPreviousImage() {
  setSelectedImage((current) =>
    (current - 1 + galleryImages.length) % galleryImages.length
  )
}

function showNextImage() {
  setSelectedImage((current) =>
    (current + 1) % galleryImages.length
  )
}

  useEffect(() => {
    let cancelled = false

    async function loadVillage() {
      setLoading(true)
      setError('')
      setVillage(null)

      try {
        const data = await getVillageById(id)

        if (!cancelled) {
          setVillage(data)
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

    loadVillage()

    return () => {
      cancelled = true
    }
  }, [id])

  if (loading) {
    return (
      <main className="village-details-page">
        <div className="village-details-content">
          <p role="status">Loading village details...</p>
        </div>
      </main>
    )
  }

  if (error) {
    return (
      <main className="village-details-page">
        <div className="village-details-content">
          <Link to="/villages" className="village-details-back">
            ← Back to Villages
          </Link>

          <p role="alert">{error}</p>
        </div>
      </main>
    )
  }

  if (!village) {
    return (
      <main className="village-details-page">
        <div className="village-details-content">
          <Link to="/villages" className="village-details-back">
            ← Back to Villages
          </Link>

          <p>Village not found.</p>
        </div>
      </main>
    )
  }

  return (
    <main className="village-details-page">

      <header
        className={`village-details-hero ${
          isSebastia ? 'sebastia-hero' : isBattir ? 'battir-hero' : ''
        }`}
      >
        <div className="village-details-hero-content">

          <span className="village-details-badge">
            🌿 Discover Palestinian Heritage
          </span>

          <h1 lang="ar" dir="rtl">
            {village.nameAr}
          </h1>

          <h2>{village.nameEn}</h2>

          <span className="village-details-location">
            📍 {village.governorate}, Palestine
          </span>

        </div>
      </header>

      <div className="village-details-content">

        <Link to="/villages" className="village-details-back">
          ← Back to Villages
        </Link>

<section className="village-details-card">

  <h3>🌿 About the Village</h3>

  {isSebastia ? (
    <>
      <p>
        Sebastia is a historic Palestinian village located
        approximately 10 kilometers northwest of Nablus.
        It is known for its remarkable archaeological heritage,
        traditional architecture, and beautiful surrounding
        landscapes.
      </p>

      <p>
        The village stands near the remains of ancient Samaria,
        an important historical city that witnessed the rise
        and development of several civilizations.
        Today, Sebastia is one of Palestine's significant
        cultural and archaeological destinations.
      </p>

      <p>
        Visitors can explore ancient ruins, historical
        buildings, and traditional village streets.
        Sebastia represents a unique connection between
        Palestinian cultural heritage and the history
        of the region.
      </p>
    </>
  ) : (
    <p>
      {village.description ||
        'No description available yet.'}
    </p>
  )}

</section>

        <section className="village-details-card">

          <h3>🏡 Village Information</h3>

          <div className="village-info-grid">

            <div className="village-info-item">
              <span>Arabic Name</span>
              <strong lang="ar" dir="rtl">
                {village.nameAr}
              </strong>
            </div>

            <div className="village-info-item">
              <span>English Name</span>
              <strong>{village.nameEn}</strong>
            </div>

            <div className="village-info-item">
              <span>Governorate</span>
              <strong>{village.governorate}</strong>
            </div>

            {village.municipality && (
              <div className="village-info-item">
                <span>Municipality</span>
                <strong>{village.municipality}</strong>
              </div>
            )}

            {village.nameOrigin && (
              <div className="village-info-item">
                <span>Name Origin</span>
                <strong>{village.nameOrigin}</strong>
              </div>
            )}

            {village.oldNames && (
              <div className="village-info-item">
                <span>Old Names</span>
                <strong>{village.oldNames}</strong>
              </div>
            )}

          </div>
        </section>

        <VillageHeritage key={id} villageId={id} />
        <VillageFeatures villageId={id} />

        {galleryImages.length > 0 && (
          <>

<section className="village-details-card">

  <h3>📸 Photo Gallery</h3>

  <div className="village-gallery">

    {galleryImages.map((image, index) => (
      <button
        type="button"
        className="village-gallery-button"
        key={image}
        onClick={() => setSelectedImage(index)}
        aria-label={`View gallery image ${index + 1}`}
      >
        <img
          src={image}
          alt={`${village.nameEn} gallery image ${index + 1}`}
          loading="lazy"
        />
      </button>
    ))}

  </div>

</section>

          </>
        )}

<section className="village-details-card">

  <h3>📍 Location & Map</h3>

  <p>
    {village.nameEn} is located in the{' '}
    {village.governorate} Governorate, Palestine.
  </p>

  {village.latitude != null &&
  village.longitude != null ? (
    <>
      <div className="village-map-container">
        <iframe
          title={`${village.nameEn} Location Map`}
          src={`https://www.openstreetmap.org/export/embed.html?bbox=${
            Number(village.longitude) - 0.02
          },${
            Number(village.latitude) - 0.015
          },${
            Number(village.longitude) + 0.02
          },${
            Number(village.latitude) + 0.015
          }&layer=mapnik&marker=${village.latitude},${village.longitude}`}
          loading="lazy"
          referrerPolicy="no-referrer-when-downgrade"
        />
      </div>

      <a
        href={`https://www.openstreetmap.org/?mlat=${village.latitude}&mlon=${village.longitude}#map=14/${village.latitude}/${village.longitude}`}
        target="_blank"
        rel="noopener noreferrer"
        className="village-map-link"
      >
        🗺️ View Larger Map ↗
      </a>
    </>
  ) : (
    <p className="village-map-placeholder">
      📍 Map will be available when village coordinates are added.
    </p>
  )}

</section>

<section className="village-details-card">
  <h3>📍 Nearby Places</h3>

  {nearbyLoading ? (
    <p role="status">Loading nearby places...</p>
  ) : nearbyError ? (
    <p role="alert">{nearbyError}</p>
  ) : nearbyPlaces.length === 0 ? (
    <p>No nearby places have been added yet.</p>
  ) : (
    <div className="village-info-grid">
      {nearbyPlaces.map((place) => (
        <div className="village-info-item" key={place.id}>
          <span>{place.placeType || 'Nearby Place'}</span>
          <strong>{place.placeName}</strong>

          {place.direction && (
            <p>Direction: {place.direction}</p>
          )}
        </div>
      ))}
    </div>
  )}
</section>

</div>

{selectedImage !== null && galleryImages.length > 0 && (
  <div
    className="village-lightbox"
    role="dialog"
    aria-modal="true"
    aria-label={`${village.nameEn} photo gallery`}
    onClick={() => setSelectedImage(null)}
  >

    <button
      type="button"
      className="village-lightbox-close"
      onClick={() => setSelectedImage(null)}
      aria-label="Close gallery"
    >
      ✕
    </button>

    <button
      type="button"
      className="village-lightbox-arrow"
      onClick={(event) => {
        event.stopPropagation()
        showPreviousImage()
      }}
      aria-label="Previous image"
    >
      ❮
    </button>

    <div
      className="village-lightbox-content"
      onClick={(event) => event.stopPropagation()}
    >
      <img
        src={galleryImages[selectedImage]}
        alt={`${village.nameEn} image ${selectedImage + 1}`}
      />

      <p>
        {selectedImage + 1} / {galleryImages.length}
      </p>
    </div>

    <button
      type="button"
      className="village-lightbox-arrow"
      onClick={(event) => {
        event.stopPropagation()
        showNextImage()
      }}
      aria-label="Next image"
    >
      ❯
    </button>

  </div>
)}
    </main>
  )
}

export default VillageDetails