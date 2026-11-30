/**
 * Base URL of the VIBE RESTful web service.
 * Relative, so requests go through the frontend's reverse proxy (same origin, no CORS).
 */
const API_BASE_URL = '/vibe-1.0.0/rest';

async function fetchJson(resource) {
  const response = await fetch(`${API_BASE_URL}/${resource}`, {
    headers: { Accept: 'application/json' }
  });
  if (!response.ok) {
    throw new Error(`HTTP error fetching ${resource}: ${response.status}`);
  }
  return await response.json();
}

async function getBmiCategories() {
  return fetchJson('categories');
}

async function getBmiStatistics() {
  return fetchJson('statistics');
}
