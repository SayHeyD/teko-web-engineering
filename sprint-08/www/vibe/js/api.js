/**
 * Base URL of the VIBE RESTful web service.
 * Relative, so requests go through the frontend's reverse proxy (same origin, no CORS).
 */
const API_BASE_URL = '/vibe-1.0.0/rest';

/**
 * Sends a request to the REST service. The bearer token of the logged-in user is added automatically.
 *
 * A 401 response on a request that carried a token means the login is no longer valid
 * (e.g. the service was restarted): the user is logged out and sent to the login page.
 *
 * @returns {Promise<object|null>} the parsed JSON body, null for empty responses
 * @throws {Error} with the message of the service's {"error": "..."} body
 */
async function apiRequest(method, resource, body) {
  const headers = { Accept: 'application/json' };
  const token = getAuthToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(`${API_BASE_URL}/${resource}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined
  });
  const data = response.status === 204 ? null : await response.json().catch(() => null);

  if (response.status === 401 && token) {
    clearSession();
    redirectToLogin();
  }
  if (!response.ok) {
    throw new Error(data && data.error ? data.error : `HTTP error ${method} ${resource}: ${response.status}`);
  }
  return data;
}

async function getBmiCategories() {
  return apiRequest('GET', 'categories');
}

async function getBmiStatistics() {
  return apiRequest('GET', 'statistics');
}

/**
 * Stores a measurement of the logged-in user via POST /measurements.
 * @param {{date: string, height: number, weight: number}} measurement date as dd.MM.yyyy
 * @returns {Promise<object>} the stored measurement
 */
async function saveMeasurement(measurement) {
  return apiRequest('POST', 'measurements', measurement);
}

/**
 * Registers a new user via POST /users.
 * @param {{firstname: string, lastname: string, login: string, password: string}} registration
 */
async function registerUser(registration) {
  return apiRequest('POST', 'users', registration);
}

/**
 * Checks the login data via POST /users/login and stores the returned token.
 */
async function loginUser(login, password) {
  const result = await apiRequest('POST', 'users/login', { login, password });
  setSession(result);
  return result.user;
}

async function logoutUser() {
  try {
    await apiRequest('POST', 'users/logout');
  } finally {
    clearSession();
  }
}

async function fetchCurrentUser() {
  return apiRequest('GET', 'users/me');
}

async function changePassword(currentPassword, newPassword) {
  return apiRequest('PUT', 'users/me/password', { currentPassword, newPassword });
}
