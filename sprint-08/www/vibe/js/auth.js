/**
 * Client-side login state.
 *
 * After a successful login the bearer token and the user are kept in the sessionStorage of the
 * browser tab, so the login survives page reloads but ends when the tab is closed.
 */
const SESSION_KEY = 'vibe.session';

function getSession() {
  try {
    const value = sessionStorage.getItem(SESSION_KEY);
    return value ? JSON.parse(value) : null;
  } catch (error) {
    return null;
  }
}

function setSession(session) {
  try {
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
  } catch (error) {
    console.error('Could not store the login:', error);
  }
}

function clearSession() {
  try {
    sessionStorage.removeItem(SESSION_KEY);
  } catch (error) {
    // nothing to clear
  }
}

function isLoggedIn() {
  return getSession() !== null;
}

function getAuthToken() {
  const session = getSession();
  return session ? session.token : null;
}

function getCurrentUser() {
  const session = getSession();
  return session ? session.user : null;
}

/**
 * Sends the user to the login page; after the login they are brought back to the current page.
 */
function redirectToLogin() {
  const current = window.location.pathname.replace(/^\/vibe/, '') || '/';
  const next = current.startsWith('/login') ? '/' : current;
  window.page.replace(`/login?next=${encodeURIComponent(next)}`);
}
