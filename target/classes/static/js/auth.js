// =====================================================================
// auth.js - JavaScript for Login / Register Page (index.html)
// =====================================================================
// This file handles:
//   1. Tab switching between Login and Register panels
//   2. Login form submission → POST /api/auth/login
//   3. Register form submission → POST /api/auth/register
//   4. Storing user info in localStorage after success
//   5. Redirecting to dashboard.html after login
//
// KEY CONCEPT: fetch() is the modern JavaScript API to make HTTP requests.
// It replaces the older XMLHttpRequest. It returns a Promise (async).
// =====================================================================


// ── CONFIGURATION ───────────────────────────────────────────────────
// Use relative path since frontend and backend are now merged
const API_BASE_URL = '/api';


// ── REDIRECT IF ALREADY LOGGED IN ───────────────────────────────────
// If there's already a userId in localStorage, user is already logged in.
// Send them straight to the dashboard without showing the login page.
(function checkAlreadyLoggedIn() {
    if (localStorage.getItem('userId')) {
        window.location.href = 'dashboard.html';
    }
})();


// ── TAB SWITCHING ───────────────────────────────────────────────────
/**
 * Switches between the "Login" and "Register" panels.
 * @param {string} tab - Either 'login' or 'register'
 */
function switchTab(tab) {
    // Update tab button active state
    document.getElementById('tab-login').classList.toggle('active', tab === 'login');
    document.getElementById('tab-register').classList.toggle('active', tab === 'register');

    // Update ARIA attributes for accessibility
    document.getElementById('tab-login').setAttribute('aria-selected', tab === 'login');
    document.getElementById('tab-register').setAttribute('aria-selected', tab === 'register');

    // Show/hide panels
    document.getElementById('panel-login').classList.toggle('hidden', tab !== 'login');
    document.getElementById('panel-register').classList.toggle('hidden', tab !== 'register');

    // Clear any error messages when switching tabs
    clearMessage('login-message');
    clearMessage('register-message');
}


// ── PASSWORD VISIBILITY TOGGLE ──────────────────────────────────────
/**
 * Toggles the input type between 'password' (hidden) and 'text' (visible).
 * @param {string} inputId - The ID of the password input element
 * @param {HTMLElement} btn - The button element that was clicked
 */
function togglePassword(inputId, btn) {
    const input = document.getElementById(inputId);
    if (input.type === 'password') {
        input.type = 'text';
        btn.textContent = '🙈';  // Show "hide" icon
    } else {
        input.type = 'password';
        btn.textContent = '👁';   // Show "show" icon
    }
}


// ── SHOW / CLEAR MESSAGES ─────────────────────────────────────────────
/**
 * Shows an info message (success or error) in the specified container.
 * @param {string} elementId - The ID of the message div
 * @param {string} text      - The message text to display
 * @param {string} type      - Either 'success' or 'error'
 */
function showMessage(elementId, text, type) {
    const el = document.getElementById(elementId);
    el.textContent = text;
    el.className = `auth-message show ${type}`;
}

function clearMessage(elementId) {
    const el = document.getElementById(elementId);
    el.textContent = '';
    el.className = 'auth-message';
}


// ── SET BUTTON LOADING STATE ─────────────────────────────────────────
/**
 * Shows/hides a loading spinner on a button during API calls.
 * @param {string} btnId   - The button element ID
 * @param {boolean} loading - true to show spinner, false to restore
 */
function setLoading(btnId, loading) {
    const btn = document.getElementById(btnId);
    const text = btn.querySelector('.btn-text');
    const spinner = btn.querySelector('.btn-spinner');
    btn.disabled = loading;
    text.classList.toggle('hidden', loading);
    spinner.classList.toggle('hidden', !loading);
}


// ── LOGIN FORM ────────────────────────────────────────────────────────
document.getElementById('login-form').addEventListener('submit', async function (e) {
    // Prevent the default form submit (which would refresh the page)
    e.preventDefault();

    const username = document.getElementById('login-username').value.trim();
    const password = document.getElementById('login-password').value;

    // Simple client-side validation before making the API call
    if (!username || !password) {
        showMessage('login-message', 'Please fill in all fields.', 'error');
        return;
    }

    setLoading('login-btn', true);
    clearMessage('login-message');

    try {
        // Make a POST request to the backend's /api/auth/login endpoint.
        // The 'body' is converted to JSON using JSON.stringify().
        // The backend reads this JSON and maps it to AuthRequest.java.
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'  // Tell the backend we're sending JSON
            },
            body: JSON.stringify({ username, password })  // The JSON payload
        });

        if (response.ok) {
            // Parse the response JSON (which maps to AuthResponse.java)
            const data = await response.json();

            // Save user info to localStorage so dashboard.html can access it.
            // localStorage persists data even after the browser tab is closed.
            localStorage.setItem('userId', data.userId);
            localStorage.setItem('username', data.username);

            showMessage('login-message', '✅ ' + data.message + ' Redirecting...', 'success');

            // Redirect to the dashboard after a short delay
            setTimeout(() => {
                window.location.href = 'dashboard.html';
            }, 800);

        } else {
            // Backend returned an error (e.g., 401 Unauthorized)
            const errorText = await response.text();
            showMessage('login-message', '❌ ' + errorText, 'error');
            setLoading('login-btn', false);
        }

    } catch (error) {
        // Network error: backend is not running, or wrong URL
        console.error('Login error:', error);
        showMessage('login-message', '❌ Cannot connect to server. Is the backend running at ' + API_BASE_URL + '?', 'error');
        setLoading('login-btn', false);
    }
});


// ── REGISTER FORM ─────────────────────────────────────────────────────
document.getElementById('register-form').addEventListener('submit', async function (e) {
    e.preventDefault();

    const username = document.getElementById('reg-username').value.trim();
    const password = document.getElementById('reg-password').value;
    const confirm  = document.getElementById('reg-confirm').value;

    // Validate inputs
    if (!username || !password || !confirm) {
        showMessage('register-message', 'Please fill in all fields.', 'error');
        return;
    }
    if (username.length < 3) {
        showMessage('register-message', 'Username must be at least 3 characters.', 'error');
        return;
    }
    if (username.includes(' ')) {
        showMessage('register-message', 'Username cannot contain spaces.', 'error');
        return;
    }
    if (password.length < 6) {
        showMessage('register-message', 'Password must be at least 6 characters.', 'error');
        return;
    }
    if (password !== confirm) {
        showMessage('register-message', 'Passwords do not match.', 'error');
        return;
    }

    setLoading('register-btn', true);
    clearMessage('register-message');

    try {
        const response = await fetch(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (response.ok) {
            const data = await response.json();
            showMessage('register-message', '✅ Account created! Switching to Login...', 'success');

            // Auto-switch to the login tab after registration
            setTimeout(() => {
                switchTab('login');
                // Pre-fill the username in the login form
                document.getElementById('login-username').value = username;
                setLoading('register-btn', false);
            }, 1200);

        } else {
            const errorText = await response.text();
            showMessage('register-message', '❌ ' + errorText, 'error');
            setLoading('register-btn', false);
        }

    } catch (error) {
        console.error('Register error:', error);
        showMessage('register-message', '❌ Cannot connect to server. Is the backend running at ' + API_BASE_URL + '?', 'error');
        setLoading('register-btn', false);
    }
});
