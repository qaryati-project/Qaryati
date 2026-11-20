const API_URL = '/api/v1/villages'

export async function getVillages({
  name = '',
  governorate = '',
  page = 0,
  size = 10,
  sortBy = 'nameAr',
  direction = 'asc',
} = {}) {
  const token = sessionStorage.getItem('token')

  const params = new URLSearchParams({
    name,
    governorate,
    page: String(page),
    size: String(size),
    sortBy,
    direction,
  })

  const response = await fetch(`${API_URL}?${params.toString()}`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  })

  if (!response.ok) {
    throw new Error(
      response.status === 401
        ? 'Your session has expired. Please log in again.'
        : 'Failed to load villages.'
    )
  }

  return response.json()
}

export async function getVillageById(id) {
  const token = sessionStorage.getItem('token')

  const response = await fetch(`/api/v1/villages/${id}`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  })

  if (!response.ok) {
    throw new Error(
      response.status === 401
        ? 'Your session has expired. Please log in again.'
        : response.status === 404
          ? 'Village not found.'
          : 'Failed to load village details.'
    )
  }

  return response.json()
}


export async function getNearbyPlaces(villageId) {
  const token = sessionStorage.getItem('token')

  const response = await fetch(
    `/api/v1/villages/${villageId}/nearby-places`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  )

  if (!response.ok) {
    throw new Error(
      response.status === 401
        ? 'Your session has expired. Please log in again.'
        : response.status === 403
          ? 'You do not have permission to view nearby places.'
          : 'Failed to load nearby places.'
    )
  }

  return response.json()
}
