// web/js/register.js

document.addEventListener('DOMContentLoaded', () => {
    const registerForm = document.getElementById('registerForm');

    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            // 1. Obtenemos y parseamos el valor de la edad
            const ageInput = document.getElementById('age').value;
            const age = parseInt(ageInput);

            // 2. Validación de seguridad en el cliente para la edad
            if (isNaN(age) || age < 17) {
                alert('Registro denegado: Debes ser mayor de 16 años (mínimo 17) para crear una cuenta.');
                return; // Detiene la ejecución, impidiendo que se haga el fetch al backend
            }

            // 3. Si pasa la validación, construimos el objeto
            const userData = {
                firstname: document.getElementById('firstname').value,
                lastname: document.getElementById('lastname').value,
                age: age,
                username: document.getElementById('username').value,
                password: document.getElementById('password').value
            };

            try {
                const response = await fetch('http://localhost:8080/api/auth/register', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(userData)
                });

                if (response.ok) {
                    alert('¡Usuario registrado exitosamente! Ahora puedes iniciar sesión.');
                    window.location.href = 'index.html';
                } else {
                    const errorData = await response.json();
                    alert('Error al registrar: ' + (errorData.message || 'El usuario ya existe o los datos son inválidos'));
                }
            } catch (error) {
                console.error('Error de conexión:', error);
                alert('No se pudo conectar con el servidor para realizar el registro.');
            }
        });
    }
});