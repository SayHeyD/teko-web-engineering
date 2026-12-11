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

/**
 * Stores a measurement via POST /measurements.
 * @param {{date: string, user: string, height: number, weight: number}} measurement date as dd.MM.yyyy
 * @returns {Promise<object>} the stored measurement
 */
async function saveMeasurement(measurement) {
  const response = await fetch(`${API_BASE_URL}/measurements`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify(measurement)
  });
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(body && body.error ? body.error : `HTTP error saving measurement: ${response.status}`);
  }
  return body;
}
