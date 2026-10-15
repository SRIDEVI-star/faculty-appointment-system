const API_BASE = '/api';

function getAuthUser() {
    const raw = localStorage.getItem('authUser');
    return raw ? JSON.parse(raw) : null;
}

function saveAuthUser(user) {
    localStorage.setItem('authUser', JSON.stringify(user));
}

function clearAuthUser() {
    localStorage.removeItem('authUser');
}

function requireRole(expectedRole) {
    const user = getAuthUser();
    if (!user || user.role !== expectedRole) {
        window.location.href = '/login';
        return null;
    }
    return user;
}

function buildQuery(params) {
    const query = Object.entries(params)
        .filter(([, v]) => v !== undefined && v !== null && v !== '')
        .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
        .join('&');
    return query ? '?' + query : '';
}

async function apiFetch(path, options = {}) {
    const user = getAuthUser();
    const headers = options.headers ? { ...options.headers } : {};
    headers['Content-Type'] = 'application/json';
    if (user && user.token) {
        headers['Authorization'] = 'Bearer ' + user.token;
    }

    const response = await fetch(API_BASE + path, { ...options, headers });

    if (response.status === 401) {
        clearAuthUser();
        window.location.href = '/login';
        throw new Error('Session expired, please log in again');
    }

    if (response.status === 403) {
        const errorBody = await safeJson(response);
        throw new Error(errorBody?.message || 'You do not have permission to perform this action');
    }

    if (!response.ok) {
        const errorBody = await safeJson(response);
        if (errorBody?.errors) {
            const firstError = Object.values(errorBody.errors)[0];
            throw new Error(firstError || 'Request failed');
        }
        throw new Error(errorBody?.message || 'Request failed');
    }

    if (response.status === 204) {
        return null;
    }

    return safeJson(response);
}

async function safeJson(response) {
    try {
        return await response.json();
    } catch (e) {
        return null;
    }
}

function showError(elementId, message) {
    const box = document.getElementById(elementId);
    if (!box) return;
    box.textContent = message;
    box.style.display = 'block';
}

function hideError(elementId) {
    const box = document.getElementById(elementId);
    if (!box) return;
    box.style.display = 'none';
}

function formatDateTime(isoString) {
    if (!isoString) return '-';
    return new Date(isoString).toLocaleString();
}

function formatTime(timeString) {
    if (!timeString) return '-';
    const [h, m] = timeString.split(':').map(Number);
    const period = h >= 12 ? 'PM' : 'AM';
    const hour12 = h % 12 === 0 ? 12 : h % 12;
    return `${hour12}:${String(m).padStart(2, '0')} ${period}`;
}

function dayLabel(day) {
    if (!day) return '-';
    return day.charAt(0) + day.slice(1).toLowerCase();
}

const STATUS_DESCRIPTIONS = {
    OPEN: 'Students are welcome to visit during free time.',
    URGENT_ONLY: 'Only urgent requests will be considered right now.',
    NOT_AVAILABLE: 'This faculty member is currently not available for meetings.'
};

function initials(name) {
    if (!name) return '?';
    const parts = name.trim().split(/\s+/);
    return parts.length === 1 ? parts[0][0].toUpperCase() : (parts[0][0] + parts[1][0]).toUpperCase();
}

function logout() {
    clearAuthUser();
    window.location.href = '/login';
}

function setNotifBadge(count) {
    const badge = document.getElementById('notifBadge');
    if (!badge) return;
    if (count > 0) {
        badge.textContent = count > 9 ? '9+' : count;
        badge.style.display = 'flex';
    } else {
        badge.style.display = 'none';
    }
}

function renderNotifList(items) {
    const list = document.getElementById('notifList');
    if (!list) return;
    if (!items || items.length === 0) {
        list.innerHTML = '<p class="notif-empty">No new notifications</p>';
        return;
    }
    list.innerHTML = items.map(text => `<div class="notif-item">${text}</div>`).join('');
}

document.addEventListener('DOMContentLoaded', () => {
    ['logoutBtn', 'sidebarLogoutBtn'].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.addEventListener('click', (e) => { e.preventDefault(); logout(); });
    });

    const user = getAuthUser();
    const userNameEl = document.getElementById('userName');
    const userAvatarEl = document.getElementById('userAvatar');
    if (user) {
        if (userNameEl) userNameEl.textContent = user.name;
        if (userAvatarEl) userAvatarEl.textContent = initials(user.name);
    }

    const userChip = document.getElementById('userChip');
    const userDropdown = document.getElementById('userDropdown');
    const notifBtn = document.getElementById('notifBtn');
    const notifDropdown = document.getElementById('notifDropdown');

    if (userChip && userDropdown) {
        userChip.addEventListener('click', (e) => {
            e.stopPropagation();
            userDropdown.style.display = userDropdown.style.display === 'block' ? 'none' : 'block';
            if (notifDropdown) notifDropdown.style.display = 'none';
        });
    }

    if (notifBtn && notifDropdown) {
        notifBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            notifDropdown.style.display = notifDropdown.style.display === 'block' ? 'none' : 'block';
            if (userDropdown) userDropdown.style.display = 'none';
        });
    }

    document.addEventListener('click', () => {
        if (userDropdown) userDropdown.style.display = 'none';
        if (notifDropdown) notifDropdown.style.display = 'none';
    });
});