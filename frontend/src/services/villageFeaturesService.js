import { apiFetch } from './api'

async function getJson(url) {
  const response = await apiFetch(url)

  if (!response.ok) {
    throw new Error(
      response.status === 401
        ? 'Your session has expired. Please log in again.'
        : response.status === 403
          ? 'You do not have permission to view this information.'
          : 'Failed to load this information.'
    )
  }

  return response.json()
}

export function getEconomicActivities(villageId) {
  return getJson(`/api/v1/villages/${villageId}/economic-activities`)
}

export function getPublicFacilities(villageId) {
  return getJson(`/api/v1/villages/${villageId}/public-facilities`)
}

export function getCulturalCharacteristics(villageId) {
  return getJson(`/api/v1/villages/${villageId}/cultural-characteristics`)
}