document.addEventListener('DOMContentLoaded', () => {
    const roleSelect = document.getElementById('role');
    const studentFields = document.getElementById('studentFields');
    const facultyFields = document.getElementById('facultyFields');
    const form = document.getElementById('registerForm');

    roleSelect.addEventListener('change', () => {
        studentFields.style.display = 'none';
        facultyFields.style.display = 'none';

        if (roleSelect.value === 'STUDENT') {
            studentFields.style.display = 'block';
        } else if (roleSelect.value === 'FACULTY') {
            facultyFields.style.display = 'block';
        }
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        hideError('errorBox');

        const role = roleSelect.value;

        const payload = {
            name: document.getElementById('name').value,
            email: document.getElementById('email').value,
            password: document.getElementById('password').value,
            role: role
        };

        if (role === 'STUDENT') {
            payload.rollNumber = document.getElementById('rollNumber').value;
            payload.department = document.getElementById('studentDepartment').value;
        } else if (role === 'FACULTY') {
            payload.department = document.getElementById('facultyDepartment').value;
            payload.cabinNumber = document.getElementById('cabinNumber').value;
        }

        try {
            const response = await fetch('/api/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            const data = await response.json();

            if (!response.ok) {
                if (data.errors) {
                    throw new Error(Object.values(data.errors)[0]);
                }
                throw new Error(data.message || 'Registration failed');
            }

            saveAuthUser(data);
            redirectToDashboard(data.role);
        } catch (err) {
            showError('errorBox', err.message);
        }
    });
});

function redirectToDashboard(role) {
    if (role === 'STUDENT') {
        window.location.href = '/student/dashboard';
    } else if (role === 'FACULTY') {
        window.location.href = '/faculty/dashboard';
    } else if (role === 'ADMIN') {
        window.location.href = '/admin/dashboard';
    }
}