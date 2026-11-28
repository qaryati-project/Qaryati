// API calls for part 4: population history, historical overview,
// timeline events and landmarks of a village.

async function getJson(url, { allowNotFound = false } = {}) {
  const token = sessionStorage.getItem('token')

  const response = await fetch(url, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  })

  // A village without an overview answers 404: that is not an error here.
  if (allowNotFound && response.status === 404) {
    return null
  }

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

export function getPopulationHistory(villageId) {
  return getJson(`/api/v1/villages/${villageId}/population`)
}

export function getVillageHistory(villageId) {
  return getJson(`/api/v1/villages/${villageId}/history`, {
    allowNotFound: true,
  })
}

export function getHistoryEvents(villageId) {
  return getJson(`/api/v1/villages/${villageId}/history-events`)
}

export function getLandmarks(villageId) {
  return getJson(`/api/v1/villages/${villageId}/landmarks`)
}