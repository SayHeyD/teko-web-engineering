/**
 * Login, registration, logout and password change.
 */

function showStatus(container, alertClass, message) {
  container.innerHTML = '';
  const alert = document.createElement('div');
  alert.className = `alert ${alertClass} mb-0`;
  alert.setAttribute('role', 'alert');
  alert.textContent = message;
  container.appendChild(alert);
}

/**
 * @returns {string} the page to return to after the login (only paths within the SPA are accepted)
 */
function getNextPath() {
  const next = new URLSearchParams(window.location.search).get('next');
  return next && next.startsWith('/') && !next.startsWith('//') ? next : '/';
}

function initLogin() {
  const form = document.getElementById('login-form');
  if (!form || form.dataset.initialized === 'true') {
    return;
  }
  form.dataset.initialized = 'true';

  const status = document.getElementById('login-status');
  const loginInput = document.getElementById('login-name');
  const passwordInput = document.getElementById('login-password');

  if (getNextPath() !== '/') {
    const notice = document.getElementById('login-notice');
    notice.className = 'mb-4';
    showStatus(notice, 'alert-info', 'Please log in to access this page.');
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    status.innerHTML = '';

    const login = loginInput.value.trim();
    const password = passwordInput.value;
    if (!login || !password) {
      showStatus(status, 'alert-danger', 'Please enter your login and password.');
      return;
    }

    const button = form.querySelector('button[type="submit"]');
    button.disabled = true;
    try {
      await loginUser(login, password);
      window.page.show(getNextPath());
    } catch (error) {
      showStatus(status, 'alert-danger', error.message);
      passwordInput.value = '';
      passwordInput.focus();
      button.disabled = false;
    }
  });
}

function initRegister() {
  const form = document.getElementById('register-form');
  if (!form || form.dataset.initialized === 'true') {
    return;
  }
  form.dataset.initialized = 'true';

  const status = document.getElementById('register-status');

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    status.innerHTML = '';

    const registration = {
      firstname: document.getElementById('register-firstname').value.trim(),
      lastname: document.getElementById('register-lastname').value.trim(),
      login: document.getElementById('register-login').value.trim(),
      password: document.getElementById('register-password').value
    };
    const confirm = document.getElementById('register-password-confirm').value;

    if (!registration.firstname || !registration.lastname || !registration.login || !registration.password) {
      showStatus(status, 'alert-danger', 'Please fill in all fields.');
      return;
    }
    if (registration.password !== confirm) {
      showStatus(status, 'alert-danger', 'The passwords do not match.');
      return;
    }

    const button = form.querySelector('button[type="submit"]');
    button.disabled = true;
    try {
      await registerUser(registration);
      // Log in right away, so the new user does not have to enter the data again
      await loginUser(registration.login, registration.password);
      window.page.show('/account');
    } catch (error) {
      showStatus(status, 'alert-danger', error.message);
      button.disabled = false;
    }
  });
}

async function initAccount() {
  const form = document.getElementById('password-form');
  if (!form || form.dataset.initialized === 'true') {
    return;
  }
  form.dataset.initialized = 'true';

  const status = document.getElementById('password-status');
  const currentInput = document.getElementById('current-password');
  const newInput = document.getElementById('new-password');
  const confirmInput = document.getElementById('new-password-confirm');

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    status.innerHTML = '';

    if (!currentInput.value || !newInput.value) {
      showStatus(status, 'alert-danger', 'Please fill in all fields.');
      return;
    }
    if (newInput.value !== confirmInput.value) {
      showStatus(status, 'alert-danger', 'The new passwords do not match.');
      return;
    }

    const button = form.querySelector('button[type="submit"]');
    button.disabled = true;
    try {
      await changePassword(currentInput.value, newInput.value);
      form.reset();
      showStatus(status, 'alert-success', 'Your password has been changed. Other sessions have been logged out.');
    } catch (error) {
      showStatus(status, 'alert-danger', `The password could not be changed: ${error.message}`);
    } finally {
      button.disabled = false;
    }
  });

  try {
    const user = await fetchCurrentUser();
    document.getElementById('account-firstname').textContent = user.firstname;
    document.getElementById('account-lastname').textContent = user.lastname;
    document.getElementById('account-login').textContent = user.login;
    document.getElementById('password-username').value = user.login;
  } catch (error) {
    console.error('Error loading the account:', error);
  }
}

async function logout() {
  try {
    await logoutUser();
  } catch (error) {
    // The local login is removed in any case
    console.error('Error logging out:', error);
  }
  window.page.replace('/');
}
