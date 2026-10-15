let currentUser = null;

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = requireRole('STUDENT');
    if (!currentUser) return;

    const welcomeName = document.getElementById('welcomeName');
    if (welcomeName) welcomeName.textContent = ', ' + currentUser.name.split(' ')[0];

    wireNavigation();

    await loadDepartmentFilter();
    await loadFacultyDirectory();
    await loadMyAppointments();

    document.getElementById('searchInput').addEventListener('input', debounce(loadFacultyDirectory, 350));
    document.getElementById('departmentFilter').addEventListener('change', loadFacultyDirectory);
    document.getElementById('availabilityFilter').addEventListener('change', loadFacultyDirectory);
    document.getElementById('backToDirectoryBtn').addEventListener('click', () => switchView('directory'));
    document.getElementById('appointmentForm').addEventListener('submit', submitAppointment);
});

function debounce(fn, delay) {
    let timer;
    return (...args) => {
        clearTimeout(timer);
        timer = setTimeout(() => fn(...args), delay);
    };
}

function wireNavigation() {
    document.querySelectorAll('[data-view]').forEach(el => {
        el.addEventListener('click', (e) => {
            e.preventDefault();
            switchView(el.getAttribute('data-view'));
        });
    });
}

function switchView(viewName) {
    document.querySelectorAll('.view').forEach(v => v.style.display = 'none');
    const target = document.getElementById('view-' + viewName);
    if (target) target.style.display = 'block';

    document.querySelectorAll('.sidebar-link[data-view]').forEach(link => {
        link.classList.toggle('active', link.getAttribute('data-view') === viewName);
    });
}

async function loadDepartmentFilter() {
    try {
        const departments = await apiFetch('/faculty/departments');
        const select = document.getElementById('departmentFilter');
        departments.forEach(dept => {
            const opt = document.createElement('option');
            opt.value = dept;
            opt.textContent = dept;
            select.appendChild(opt);
        });
    } catch (err) {
        console.error('Failed to load departments', err);
    }
}

async function loadFacultyDirectory() {
    const search = document.getElementById('searchInput').value;
    const department = document.getElementById('departmentFilter').value;
    const availability = document.getElementById('availabilityFilter').value;

    try {
        const query = buildQuery({ search, department, availability });
        const facultyList = await apiFetch('/faculty' + query);
        renderFacultyGrid(facultyList);
        document.getElementById('statTotalFaculty').textContent = facultyList.length;
        document.getElementById('statOpenFaculty').textContent = facultyList.filter(f => f.availabilityStatus === 'OPEN').length;
    } catch (err) {
        alert('Failed to load faculty: ' + err.message);
    }
}

function renderFacultyGrid(facultyList) {
    const container = document.getElementById('facultyList');
    const emptyState = document.getElementById('facultyEmptyState');
    container.innerHTML = '';

    if (facultyList.length === 0) {
        emptyState.style.display = 'block';
        return;
    }
    emptyState.style.display = 'none';

    facultyList.forEach(faculty => {
        const card = document.createElement('div');
        card.className = 'faculty-card';
        card.innerHTML = `
            <div class="faculty-card-top">
                <div class="faculty-card-avatar">${initials(faculty.name)}</div>
                <span class="badge badge-${faculty.availabilityStatus}">${faculty.availabilityStatus.replace('_', ' ')}</span>
            </div>
            <h3 class="faculty-card-name">${faculty.name}</h3>
            <p class="faculty-card-dept">${faculty.department || 'Department not set'}</p>
            <div class="faculty-card-meta">Cabin ${faculty.cabinNumber || '-'}</div>
            <button class="btn btn-outline btn-small full-width">View Profile</button>
        `;
        card.querySelector('button').addEventListener('click', () => openFacultyDetail(faculty.id));
        container.appendChild(card);
    });
}

async function openFacultyDetail(facultyId) {
    try {
        const [faculty, courses, timetable] = await Promise.all([
            apiFetch('/faculty/' + facultyId),
            apiFetch('/faculty/' + facultyId + '/courses'),
            apiFetch('/faculty/' + facultyId + '/timetable')
        ]);

        document.getElementById('modalFacultyId').value = faculty.id;
        document.getElementById('detailAvatar').textContent = initials(faculty.name);
        document.getElementById('detailName').textContent = faculty.name;
        document.getElementById('detailDepartment').textContent = faculty.department || 'Department not set';
        document.getElementById('detailCabin').textContent = faculty.cabinNumber || '-';
        document.getElementById('detailEmail').textContent = faculty.email;

        const statusBadge = document.getElementById('detailStatusBadge');
        statusBadge.textContent = faculty.availabilityStatus.replace('_', ' ');
        statusBadge.className = 'badge badge-' + faculty.availabilityStatus;

        document.getElementById('statusDot').className = 'status-dot status-dot-' + faculty.availabilityStatus;
        document.getElementById('statusLabel').textContent = faculty.availabilityStatus.replace('_', ' ');
        document.getElementById('statusDesc').textContent = STATUS_DESCRIPTIONS[faculty.availabilityStatus] || '';

        const coursesContainer = document.getElementById('detailCourses');
        coursesContainer.innerHTML = courses.length
            ? courses.map(c => `<span class="course-chip">${c.courseCode} &middot; ${c.courseName}</span>`).join('')
            : '<p class="empty-state">No courses added yet.</p>';

        const timetableBody = document.getElementById('detailTimetableBody');
        const timetableEmpty = document.getElementById('timetableEmptyState');
        if (timetable.length === 0) {
            timetableBody.innerHTML = '';
            timetableEmpty.style.display = 'block';
        } else {
            timetableEmpty.style.display = 'none';
            timetableBody.innerHTML = timetable.map(slot => `
                <tr>
                    <td>${dayLabel(slot.dayOfWeek)}</td>
                    <td>${formatTime(slot.startTime)} - ${formatTime(slot.endTime)}</td>
                </tr>
            `).join('');
        }

        hideError('requestErrorBox');
        document.getElementById('appointmentForm').reset();
        switchView('detail');
    } catch (err) {
        alert('Failed to load faculty details: ' + err.message);
    }
}

async function submitAppointment(e) {
    e.preventDefault();
    hideError('requestErrorBox');

    const date = document.getElementById('requestDate').value;
    const time = document.getElementById('requestTime').value;

    if (!date || !time) {
        showError('requestErrorBox', 'Please select both a date and a time');
        return;
    }

    const payload = {
        facultyId: parseInt(document.getElementById('modalFacultyId').value, 10),
        requestedStartTime: `${date}T${time}`,
        reason: document.getElementById('reason').value,
        urgent: document.getElementById('urgent').checked
    };

    try {
        await apiFetch('/appointments', { method: 'POST', body: JSON.stringify(payload) });
        document.getElementById('appointmentForm').reset();
        await loadMyAppointments();
        alert('Appointment request submitted successfully!');
        switchView('requests');
    } catch (err) {
        showError('requestErrorBox', err.message);
    }
}

async function loadMyAppointments() {
    try {
        const appointments = await apiFetch('/appointments/student');
        renderAppointmentsTable(appointments);
        renderRecentAppointments(appointments);
        document.getElementById('statPending').textContent = appointments.filter(a => a.status === 'PENDING').length;
        document.getElementById('statApproved').textContent = appointments.filter(a => a.status === 'APPROVED').length;
        updateStudentNotifications(appointments);
    } catch (err) {
        alert('Failed to load appointments: ' + err.message);
    }
}

function renderAppointmentsTable(appointments) {
    const body = document.getElementById('appointmentsBody');
    body.innerHTML = appointments.length ? appointments.map(a => `
        <tr>
            <td>${a.facultyName}</td>
            <td>${formatDateTime(a.requestedStartTime)}</td>
            <td>${a.reason}</td>
            <td>${a.urgent ? 'Yes' : 'No'}</td>
            <td><span class="badge badge-${a.status}">${a.status}</span></td>
        </tr>
    `).join('') : `<tr><td colspan="5" class="empty-state">No appointment requests yet.</td></tr>`;
}

function renderRecentAppointments(appointments) {
    const body = document.getElementById('recentAppointmentsBody');
    const recent = [...appointments].reverse().slice(0, 5);
    body.innerHTML = recent.length ? recent.map(a => `
        <tr>
            <td>${a.facultyName}</td>
            <td>${formatDateTime(a.requestedStartTime)}</td>
            <td><span class="badge badge-${a.status}">${a.status}</span></td>
        </tr>
    `).join('') : `<tr><td colspan="3" class="empty-state">No requests yet.</td></tr>`;
}

function updateStudentNotifications(appointments) {
    const resolved = appointments.filter(a => a.status !== 'PENDING');
    setNotifBadge(resolved.length);
    renderNotifList(resolved.slice(-5).reverse().map(a =>
        `Your request with <strong>${a.facultyName}</strong> was <strong>${a.status}</strong>`
    ));
}