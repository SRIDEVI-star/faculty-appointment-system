document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('loginForm');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        hideError('errorBox');

        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;

        try {
            const response = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || 'Login failed');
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