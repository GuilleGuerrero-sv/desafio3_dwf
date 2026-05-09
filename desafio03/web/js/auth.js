// js/auth.js
document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('loginForm');
    const btnGithub = document.getElementById('btnGithub');

    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            const payload = {
                username: document.getElementById('username').value,
                password: document.getElementById('password').value
            };

            try {
                const response = await fetch('http://localhost:8080/api/auth/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });

                if (response.ok) {
                    const data = await response.json();
                    // Guardar datos de sesión
                    localStorage.setItem('token', data.token);
                    localStorage.setItem('role', data.role);

                    // CAPTURAMOS EL USUARIO DEL FORMULARIO Y LO GUARDAMOS
                    const usernameInput = document.getElementById('username').value;
                    localStorage.setItem('username', usernameInput);

                    window.location.href = 'dashboard.html';
                } else {
                    alert("Error en las credenciales");
                }
            } catch (error) {
                console.error("Error de conexión", error);
            }
        });
    }

    if (btnGithub) {
        btnGithub.addEventListener('click', () => {
            window.location.href = 'http://localhost:8080/oauth2/authorization/github';
        });
    }
});