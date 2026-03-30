// =====================================================================
// dashboard.js - JavaScript for Dashboard Page (dashboard.html)
// =====================================================================
// This file handles:
//   1. Auth guard: redirect to login if not logged in
//   2. Loading all job applications from the backend
//   3. Rendering application cards dynamically
//   4. Add / Edit / Delete operations (CRUD)
//   5. Modal open/close logic
//   6. Search and filter functionality
//   7. Stats bar update
//   8. Logout
//
// CONCEPT: All data is fetched from the Spring Boot backend via fetch().
// The userId stored in localStorage is sent with each request so the
// backend can scope results to the correct user.
// =====================================================================


// ── CONFIGURATION ──────────────────────────────────────────────────
// Use relative path since frontend and backend are now merged
const API_BASE_URL = '/api';


// ── STATE VARIABLES ─────────────────────────────────────────────────
// These variables hold the current application state in memory.
let allApplications = [];  // All applications loaded from the backend
let pendingDeleteId = null; // ID of the application pending deletion


// ── AUTH GUARD ──────────────────────────────────────────────────────
// If userId is NOT in localStorage, the user is not logged in.
// Redirect them back to the login page immediately.
const userId = localStorage.getItem('userId');
const username = localStorage.getItem('username');

if (!userId) {
    alert('Please log in first!');
    window.location.href = 'index.html';
}

// Show the logged-in username in the navbar
document.getElementById('nav-username').textContent = username || 'User';


// ── LOGOUT ──────────────────────────────────────────────────────────
/**
 * Clears localStorage and redirects to the login page.
 * Called when the user clicks the "Logout" button.
 */
function logout() {
    localStorage.removeItem('userId');
    localStorage.removeItem('username');
    window.location.href = 'index.html';
}


// ── PAGE INITIALIZATION ──────────────────────────────────────────────
// When the page loads, fetch and display all job applications.
document.addEventListener('DOMContentLoaded', () => {
    loadApplications();
});


// ── LOAD APPLICATIONS FROM BACKEND ─────────────────────────────────
/**
 * Sends a GET request to /api/jobs?userId=X and renders the results.
 * Shows a loading spinner while fetching.
 */
async function loadApplications() {
    showLoadingState(true);

    try {
        // GET /api/jobs?userId=1  → Returns all applications for this user
        const response = await fetch(`${API_BASE_URL}/jobs?userId=${userId}`);

        if (!response.ok) {
            throw new Error('Failed to fetch applications (HTTP ' + response.status + ')');
        }

        // Parse the JSON array of JobApplication objects
        allApplications = await response.json();

        renderApplications(allApplications);
        updateStats(allApplications);

    } catch (error) {
        console.error('Error loading applications:', error);
        showError('Could not load applications. Is the backend running at ' + API_BASE_URL + '?');
    } finally {
        showLoadingState(false);
    }
}


// ── RENDER APPLICATION CARDS ─────────────────────────────────────────
/**
 * Takes an array of application objects and renders card HTML for each.
 * @param {Array} apps - Array of JobApplication objects from the backend
 */
function renderApplications(apps) {
    const grid = document.getElementById('applications-grid');
    const emptyState = document.getElementById('empty-state');

    grid.innerHTML = '';  // Clear existing cards

    if (apps.length === 0) {
        emptyState.classList.remove('hidden');
        return;
    }

    emptyState.classList.add('hidden');

    // Map of status to a left-border accent color
    const accentColors = {
        'APPLIED':             '#6c63ff',
        'UNDER_REVIEW':        '#f59e0b',
        'INTERVIEW_SCHEDULED': '#3b82f6',
        'OFFER_RECEIVED':      '#22c55e',
        'REJECTED':            '#ef4444',
        'NOT_SELECTED':        '#f43f5e',
        'WITHDRAWN':           '#6b7280',
    };

    apps.forEach(app => {
        const card = document.createElement('div');
        card.className = 'app-card';
        card.style.setProperty('--card-accent', accentColors[app.status] || '#6b7280');

        // Format status text (e.g., "INTERVIEW_SCHEDULED" → "Interview Scheduled")
        const statusLabel = formatStatus(app.status);

        // Build dates HTML
        let datesHtml = '';
        if (app.appliedDate) {
            datesHtml += `<span class="card-date-item">📅 Applied: ${formatDate(app.appliedDate)}</span>`;
        }
        if (app.interviewDate) {
            datesHtml += `<span class="card-date-item">🗓 Interview: ${formatDate(app.interviewDate)}</span>`;
        }

        // Notes section
        const notesHtml = app.notes
            ? `<div class="card-notes">${escapeHtml(app.notes)}</div>`
            : '';

        // Fake/scam badge
        const fakeBadge = app.flaggedFake
            ? `<span class="fake-badge">🚩 Flagged Fake</span>`
            : '';

        card.innerHTML = `
            <div class="card-header">
                <div>
                    <div class="card-company">${escapeHtml(app.companyName)}</div>
                    <div class="card-role">${escapeHtml(app.role)}</div>
                </div>
                ${fakeBadge}
            </div>

            <div>
                <span class="status-badge status-${app.status}">${statusLabel}</span>
            </div>

            ${datesHtml ? `<div class="card-dates">${datesHtml}</div>` : ''}

            ${notesHtml}

            <div class="card-actions">
                <button class="card-btn-edit" onclick="openEditModal(${app.id})">✏️ Edit</button>
                <button class="card-btn-delete" onclick="confirmDelete(${app.id})">🗑 Delete</button>
            </div>
        `;

        grid.appendChild(card);
    });
}


// ── STATS BAR ────────────────────────────────────────────────────────
/**
 * Counts applications by status and updates the stats numbers.
 * @param {Array} apps - All application objects
 */
function updateStats(apps) {
    document.getElementById('count-total').textContent = apps.length;

    document.getElementById('count-interview').textContent =
        apps.filter(a => a.status === 'INTERVIEW_SCHEDULED').length;

    document.getElementById('count-offer').textContent =
        apps.filter(a => a.status === 'OFFER_RECEIVED').length;

    document.getElementById('count-rejected').textContent =
        apps.filter(a => a.status === 'REJECTED').length;
}


// ── SEARCH & FILTER ──────────────────────────────────────────────────
/**
 * Filters the displayed cards based on the search input and status dropdown.
 * Operates on the already-loaded `allApplications` array (no API call needed).
 */
function filterApplications() {
    const searchTerm = document.getElementById('search-input').value.toLowerCase();
    const statusFilter = document.getElementById('status-filter').value;

    const filtered = allApplications.filter(app => {
        // Match search text against company name and role
        const matchesSearch =
            !searchTerm ||
            app.companyName.toLowerCase().includes(searchTerm) ||
            app.role.toLowerCase().includes(searchTerm);

        // Match status filter
        const matchesStatus = !statusFilter || app.status === statusFilter;

        return matchesSearch && matchesStatus;
    });

    renderApplications(filtered);
}


// ── MODAL: OPEN FOR ADDING ────────────────────────────────────────────
/**
 * Opens the modal with a blank form for adding a new application.
 */
function openAddModal() {
    document.getElementById('modal-title').textContent = 'Add Application';
    document.getElementById('save-btn').textContent = 'Save Application';
    resetForm();
    openModal();
}


// ── MODAL: OPEN FOR EDITING ───────────────────────────────────────────
/**
 * Opens the modal pre-filled with an existing application's data.
 * @param {number} appId - The ID of the application to edit
 */
function openEditModal(appId) {
    // Find the application in our local data array (no API call needed)
    const app = allApplications.find(a => a.id === appId);
    if (!app) return;

    document.getElementById('modal-title').textContent = 'Edit Application';
    document.getElementById('save-btn').textContent = 'Update Application';

    // Pre-fill form with existing values
    document.getElementById('app-id').value = app.id;
    document.getElementById('app-company').value = app.companyName;
    document.getElementById('app-role').value = app.role;
    document.getElementById('app-applied-date').value = app.appliedDate || '';
    document.getElementById('app-status').value = app.status;
    document.getElementById('app-interview-date').value = app.interviewDate || '';
    document.getElementById('app-fake').checked = app.flaggedFake;
    document.getElementById('app-notes').value = app.notes || '';

    openModal();
}


// ── MODAL OPEN/CLOSE ──────────────────────────────────────────────────
function openModal() {
    document.getElementById('modal-overlay').classList.remove('hidden');
    document.getElementById('modal-message').className = 'auth-message';
    document.body.style.overflow = 'hidden';  // Prevent background scrolling
}

function closeModal() {
    document.getElementById('modal-overlay').classList.add('hidden');
    document.body.style.overflow = '';
    resetForm();
}

// Close modal when clicking the dark backdrop
document.getElementById('modal-overlay').addEventListener('click', function (e) {
    if (e.target === this) closeModal();
});

// Close modal with Escape key
document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
        closeModal();
        closeDeleteModal();
    }
});


// ── FORM RESET ────────────────────────────────────────────────────────
function resetForm() {
    document.getElementById('application-form').reset();
    document.getElementById('app-id').value = '';
    document.getElementById('modal-message').className = 'auth-message';
}


// ── FORM SUBMIT: ADD OR UPDATE ────────────────────────────────────────
document.getElementById('application-form').addEventListener('submit', async function (e) {
    e.preventDefault();

    const appId = document.getElementById('app-id').value;  // Empty = Add, number = Edit
    const companyName = document.getElementById('app-company').value.trim();
    const role = document.getElementById('app-role').value.trim();
    const appliedDate = document.getElementById('app-applied-date').value;
    const status = document.getElementById('app-status').value;
    const interviewDate = document.getElementById('app-interview-date').value;
    const flaggedFake = document.getElementById('app-fake').checked;
    const notes = document.getElementById('app-notes').value.trim();

    // Validation
    if (!companyName || !role || !status) {
        showModalMessage('Please fill in Company Name, Role, and Status.', 'error');
        return;
    }

    // Build the JobApplication JSON payload
    const payload = {
        companyName,
        role,
        appliedDate: appliedDate || null,
        status,
        interviewDate: interviewDate || null,
        flaggedFake,
        notes: notes || null
    };

    const saveBtn = document.getElementById('save-btn');
    saveBtn.disabled = true;
    saveBtn.textContent = 'Saving...';

    try {
        let response;

        if (appId) {
            // UPDATE: PUT /api/jobs/{id}?userId=X
            response = await fetch(`${API_BASE_URL}/jobs/${appId}?userId=${userId}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
        } else {
            // ADD: POST /api/jobs?userId=X
            response = await fetch(`${API_BASE_URL}/jobs?userId=${userId}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
        }

        if (response.ok) {
            closeModal();
            // Reload all applications to reflect the change
            await loadApplications();
        } else {
            const errorText = await response.text();
            showModalMessage('Error: ' + errorText, 'error');
            saveBtn.disabled = false;
            saveBtn.textContent = appId ? 'Update Application' : 'Save Application';
        }

    } catch (error) {
        console.error('Save error:', error);
        showModalMessage('Cannot connect to server. Is the backend running?', 'error');
        saveBtn.disabled = false;
        saveBtn.textContent = appId ? 'Update Application' : 'Save Application';
    }
});


// ── DELETE CONFIRMATION ───────────────────────────────────────────────
/**
 * Shows the delete confirmation modal.
 * @param {number} appId - ID of the application to potentially delete
 */
function confirmDelete(appId) {
    pendingDeleteId = appId;
    document.getElementById('delete-modal-overlay').classList.remove('hidden');
    document.body.style.overflow = 'hidden';

    // Setup the confirm button click
    document.getElementById('confirm-delete-btn').onclick = () => deleteApplication(appId);
}

function closeDeleteModal() {
    pendingDeleteId = null;
    document.getElementById('delete-modal-overlay').classList.add('hidden');
    document.body.style.overflow = '';
}

document.getElementById('delete-modal-overlay').addEventListener('click', function (e) {
    if (e.target === this) closeDeleteModal();
});

/**
 * Sends a DELETE request to the backend and refreshes the list.
 * @param {number} appId - ID of the application to delete
 */
async function deleteApplication(appId) {
    const confirmBtn = document.getElementById('confirm-delete-btn');
    confirmBtn.disabled = true;
    confirmBtn.textContent = 'Deleting...';

    try {
        // DELETE /api/jobs/{id}?userId=X
        const response = await fetch(`${API_BASE_URL}/jobs/${appId}?userId=${userId}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            closeDeleteModal();
            await loadApplications();
        } else {
            const errorText = await response.text();
            alert('Error: ' + errorText);
            confirmBtn.disabled = false;
            confirmBtn.textContent = 'Yes, Delete';
        }

    } catch (error) {
        console.error('Delete error:', error);
        alert('Cannot connect to server. Is the backend running?');
        confirmBtn.disabled = false;
        confirmBtn.textContent = 'Yes, Delete';
    }
}


// ── HELPER FUNCTIONS ─────────────────────────────────────────────────
/**
 * Shows a message inside the modal form.
 */
function showModalMessage(text, type) {
    const el = document.getElementById('modal-message');
    el.textContent = text;
    el.className = `auth-message show ${type}`;
}

/**
 * Shows/hides the loading spinner centered on the page.
 */
function showLoadingState(isLoading) {
    document.getElementById('loading-state').classList.toggle('hidden', !isLoading);
}

/**
 * Shows a generic error message in the grid area.
 */
function showError(msg) {
    const grid = document.getElementById('applications-grid');
    grid.innerHTML = `<p style="color: var(--color-danger); padding: 1rem;">${msg}</p>`;
}

/**
 * Formats a status key into a human-readable label.
 * e.g., "INTERVIEW_SCHEDULED" → "Interview Scheduled"
 */
function formatStatus(status) {
    const labels = {
        'APPLIED':             'Applied',
        'UNDER_REVIEW':        'Under Review',
        'INTERVIEW_SCHEDULED': 'Interview Scheduled',
        'OFFER_RECEIVED':      'Offer Received 🎉',
        'REJECTED':            'Rejected',
        'NOT_SELECTED':        'Not Selected',
        'WITHDRAWN':           'Withdrawn',
    };
    return labels[status] || status;
}

/**
 * Formats an ISO date string like "2024-04-01" to "Apr 1, 2024".
 */
function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr + 'T00:00:00');  // Force local timezone
    return date.toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
}

/**
 * Escapes HTML to prevent XSS attacks when displaying user-entered text.
 * This is IMPORTANT when inserting user data into innerHTML.
 */
function escapeHtml(str) {
    if (!str) return '';
    return str
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}
