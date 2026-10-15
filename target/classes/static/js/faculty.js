let currentUser = null;

document.addEventListener('DOMContentLoaded', async () => {
    currentUser = requireRole('FACULTY');
    if (!currentUser) return;

    await loadAvailability();
    await loadCourses();
    await loadTimetable();
    await loadAppointments();

    document.getElementById('updateAvailabilityBtn').addEventListener('click', updateAvailability);
    document.getElementById('courseForm').addEventListener('submit', addCourse);
    document.getElementById('timetableForm').addEventListener('submit', addTimetableSlot);
});

async function loadAvailability() {
    try {
        const faculty = await apiFetch('/faculty/' + currentUser.id);
        document.getElementById('availabilityStatus').value = faculty.availabilityStatus;
    } catch (err) {
        alert('Failed to load availability: ' + err.message);
    }
}

async function updateAvailability() {
    const status = document.getElementById('availabilityStatus').value;
    try {
        await apiFetch(`/faculty/${currentUser.id}/availability?status=${status}`, { method: 'PUT' });
        alert('Availability updated to ' + status);
    } catch (err) {
        alert('Failed to update availability: ' + err.message);
    }
}

async function loadCourses() {
    try {
        const courses = await apiFetch('/faculty/' + currentUser.id + '/courses');
        const body = document.getElementById('coursesBody');
        body.innerHTML = courses.length ? courses.map(course => `
            <tr>
                <td>${course.courseCode}</td>
                <td>${course.courseName}</td>
                <td><button class="btn btn-danger btn-small" onclick="deleteCourse(${course.id})">Delete</button></td>
            </tr>
        `).join('') : `<tr><td colspan="3" class="empty-state">No courses added yet.</td></tr>`;
    } catch (err) {
        alert('Failed to load courses: ' + err.message);
    }
}

async function addCourse(e) {
    e.preventDefault();
    const payload = {
        courseCode: document.getElementById('courseCode').value,
        courseName: document.getElementById('courseName').value
    };
    try {
        await apiFetch('/courses', { method: 'POST', body: JSON.stringify(payload) });
        document.getElementById('courseForm').reset();
        await loadCourses();
    } catch (err) {
        alert('Failed to add course: ' + err.message);
    }
}

async function deleteCourse(courseId) {
    if (!confirm('Delete this course?')) return;
    try {
        await apiFetch('/courses/' + courseId, { method: 'DELETE' });
        await loadCourses();
    } catch (err) {
        alert('Failed to delete course: ' + err.message);
    }
}

async function loadTimetable() {
    try {
        const slots = await apiFetch('/faculty/timetable/me');
        const body = document.getElementById('timetableBody');
        body.innerHTML = slots.length ? slots.map(slot => `
            <tr>
                <td>${dayLabel(slot.dayOfWeek)}</td>
                <td>${formatTime(slot.startTime)} - ${formatTime(slot.endTime)}</td>
                <td><button class="btn btn-danger btn-small" onclick="deleteTimetableSlot(${slot.id})">Delete</button></td>
            </tr>
        `).join('') : `<tr><td colspan="3" class="empty-state">No timetable slots added yet.</td></tr>`;
    } catch (err) {
        alert('Failed to load timetable: ' + err.message);
    }
}

async function addTimetableSlot(e) {
    e.preventDefault();
    hideError('timetableErrorBox');

    const payload = {
        dayOfWeek: document.getElementById('slotDay').value,
        startTime: document.getElementById('slotStart').value,
        endTime: document.getElementById('slotEnd').value
    };

    try {
        await apiFetch('/faculty/timetable', { method: 'POST', body: JSON.stringify(payload) });
        document.getElementById('timetableForm').reset();
        await loadTimetable();
    } catch (err) {
        showError('timetableErrorBox', err.message);
    }
}

async function deleteTimetableSlot(slotId) {
    if (!confirm('Delete this timetable slot?')) return;
    try {
        await apiFetch('/faculty/timetable/' + slotId, { method: 'DELETE' });
        await loadTimetable();
    } catch (err) {
        alert('Failed to delete slot: ' + err.message);
    }
}

async function loadAppointments() {
    try {
        const appointments = await apiFetch('/appointments/faculty');
        const body = document.getElementById('appointmentsBody');
        body.innerHTML = appointments.length ? appointments.map(a => {
            const actionButtons = a.status === 'PENDING'
                ? `<button class="btn btn-success btn-small" onclick="respondAppointment(${a.id}, 'approve')">Approve</button>
                   <button class="btn btn-danger btn-small" onclick="respondAppointment(${a.id}, 'reject')">Reject</button>`
                : '-';
            return `
                <tr>
                    <td>${a.studentName}</td>
                    <td>${formatDateTime(a.requestedStartTime)}</td>
                    <td>${a.reason}</td>
                    <td>${a.urgent ? 'Yes' : 'No'}</td>
                    <td><span class="badge badge-${a.status}">${a.status}</span></td>
                    <td>${actionButtons}</td>
                </tr>
            `;
        }).join('') : `<tr><td colspan="6" class="empty-state">No appointment requests yet.</td></tr>`;

        updateFacultyNotifications(appointments);
    } catch (err) {
        alert('Failed to load appointments: ' + err.message);
    }
}

async function respondAppointment(appointmentId, action) {
    try {
        await apiFetch(`/appointments/${appointmentId}/${action}`, { method: 'PUT' });
        await loadAppointments();
    } catch (err) {
        alert('Failed to update appointment: ' + err.message);
    }
}

function updateFacultyNotifications(appointments) {
    const urgentPending = appointments.filter(a => a.urgent && a.status === 'PENDING');
    setNotifBadge(urgentPending.length);
    renderNotifList(urgentPending.map(a =>
        `Urgent request from <strong>${a.studentName}</strong>: ${a.reason}`
    ));
}