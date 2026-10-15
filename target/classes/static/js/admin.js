document.addEventListener('DOMContentLoaded', async () => {
    const user = requireRole('ADMIN');
    if (!user) return;

    await loadDepartments();
    await loadStudents();
    await loadFaculty();
});

async function loadDepartments() {
    try {
        const departments = await apiFetch('/admin/departments');
        const container = document.getElementById('departmentsList');
        container.innerHTML = '';

        if (departments.length === 0) {
            container.innerHTML = '<p>No departments yet.</p>';
            return;
        }

        departments.forEach(dept => {
            const tag = document.createElement('span');
            tag.className = 'tag';
            tag.textContent = dept;
            container.appendChild(tag);
        });
    } catch (err) {
        alert('Failed to load departments: ' + err.message);
    }
}

async function loadStudents() {
    try {
        const students = await apiFetch('/admin/students');
        const body = document.getElementById('studentsBody');
        body.innerHTML = '';

        students.forEach(s => {
            const row = document.createElement('tr');
            const actionBtn = s.active
                ? `<button class="btn btn-danger btn-small" onclick="toggleStudent(${s.id}, false)">Deactivate</button>`
                : `<button class="btn btn-success btn-small" onclick="toggleStudent(${s.id}, true)">Reactivate</button>`;

            row.innerHTML = `
                <td>${s.name}</td>
                <td>${s.email}</td>
                <td>${s.rollNumber || '-'}</td>
                <td>${s.department || '-'}</td>
                <td><span class="badge ${s.active ? 'badge-active' : 'badge-inactive'}">${s.active ? 'Active' : 'Inactive'}</span></td>
                <td>${actionBtn}</td>
            `;
            body.appendChild(row);
        });
    } catch (err) {
        alert('Failed to load students: ' + err.message);
    }
}

async function toggleStudent(id, activate) {
    const action = activate ? 'reactivate' : 'deactivate';
    try {
        await apiFetch(`/admin/students/${id}/${action}`, { method: 'PUT' });
        await loadStudents();
    } catch (err) {
        alert('Failed to update student: ' + err.message);
    }
}

async function loadFaculty() {
    try {
        const facultyList = await apiFetch('/admin/faculty');
        const body = document.getElementById('facultyBody');
        body.innerHTML = '';

        facultyList.forEach(f => {
            const row = document.createElement('tr');
            const actionBtn = f.active
                ? `<button class="btn btn-danger btn-small" onclick="toggleFaculty(${f.id}, false)">Deactivate</button>`
                : `<button class="btn btn-success btn-small" onclick="toggleFaculty(${f.id}, true)">Reactivate</button>`;

            row.innerHTML = `
                <td>${f.name}</td>
                <td>${f.email}</td>
                <td>${f.cabinNumber || '-'}</td>
                <td>${f.department || '-'}</td>
                <td><span class="badge badge-${f.availabilityStatus}">${f.availabilityStatus}</span></td>
                <td><span class="badge ${f.active ? 'badge-active' : 'badge-inactive'}">${f.active ? 'Active' : 'Inactive'}</span></td>
                <td>${actionBtn}</td>
            `;
            body.appendChild(row);
        });
    } catch (err) {
        alert('Failed to load faculty: ' + err.message);
    }
}

async function toggleFaculty(id, activate) {
    const action = activate ? 'reactivate' : 'deactivate';
    try {
        await apiFetch(`/admin/faculty/${id}/${action}`, { method: 'PUT' });
        await loadFaculty();
    } catch (err) {
        alert('Failed to update faculty: ' + err.message);
    }
}