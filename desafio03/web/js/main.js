// web/js/main.js

document.addEventListener('DOMContentLoaded', () => {
    // 1. INTENTAR CAPTURAR PARÁMETROS DE REDIRECCIÓN (LOGIN OAUTH2 GITHUB)
    const urlParams = new URLSearchParams(window.location.search);
    const tokenParam = urlParams.get('token');
    const usernameParam = urlParams.get('username');
    const roleParam = urlParams.get('role');

    if (tokenParam && usernameParam && roleParam) {
        // Guardamos las credenciales obtenidas de GitHub de forma segura en local
        localStorage.setItem('token', tokenParam);
        localStorage.setItem('username', usernameParam);
        localStorage.setItem('role', roleParam);

        // Limpiamos la URL para una navegación elegante sin exponer parámetros visibles
        window.history.replaceState({}, document.title, window.location.pathname);
    }

    // 2. VERIFICACIÓN DE SESIÓN ACTIVA
    const token = localStorage.getItem('token');
    const username = localStorage.getItem('username');
    const role = localStorage.getItem('role');

    if (!token) {
        alert('Sesión no válida. Inicia sesión nuevamente.');
        window.location.href = 'index.html';
        return;
    }

    // Mostrar el saludo correcto en la barra de navegación unificada
    const welcomeUser = document.getElementById('welcomeUser');
    if (welcomeUser) {
        welcomeUser.textContent = `Usuario: ${username}`;
    }

    // MOSTRAR U OCULTAR BOTÓN DE ADMIN SEGÚN EL ROL
    const adminLink = document.getElementById('adminLink');
    if (adminLink && role === 'ROLE_ADMIN') {
        adminLink.classList.remove('hidden');
    }

    // Evento de salida de sesión (Logout)
    const btnLogout = document.getElementById('btnLogout');
    if (btnLogout) {
        btnLogout.addEventListener('click', () => {
            localStorage.clear();
            window.location.href = 'index.html';
        });
    }
});