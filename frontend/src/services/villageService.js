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
