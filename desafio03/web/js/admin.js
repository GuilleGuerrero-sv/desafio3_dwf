// web/js/admin.js

// 1. Convertimos el callback de carga del DOM en async para poder usar await
document.addEventListener('DOMContentLoaded', async () => {
    // Doble verificación de Seguridad en la ruta
    const role = localStorage.getItem('role');
    const username = localStorage.getItem('username');
    const token = localStorage.getItem('token');

    if (!token || role !== 'ROLE_ADMIN') {
        alert('Acceso denegado. Se requieren permisos de administrador.');
        window.location.href = 'dashboard.html';
        return;
    }

    // Mostrar el usuario arriba a la derecha
    const welcomeUser = document.getElementById('welcomeUser');
    if (welcomeUser) {
        welcomeUser.textContent = `Admin: ${username}`;
    }

    // Configurar restricción de fecha mínima (futura) para la creación de eventos
    const eventDateInput = document.getElementById('eventDate');
    if (eventDateInput) {
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, '0');
        const day = String(now.getDate()).padStart(2, '0');
        const hours = String(now.getHours()).padStart(2, '0');
        const minutes = String(now.getMinutes()).padStart(2, '0');

        eventDateInput.min = `${year}-${month}-${day}T${hours}:${minutes}`;
    }

    // Cargar la lista inicial de eventos del panel de manera asíncrona controlada
    try {
        await loadAdminEvents();
    } catch (error) {
        console.error("Error durante la carga inicial de eventos:", error);
    }

    // Evento de salida de sesión
    const btnLogout = document.getElementById('btnLogout');
    if (btnLogout) {
        btnLogout.addEventListener('click', () => {
            localStorage.clear();
            window.location.href = 'index.html';
        });
    }

    // Listener para la creación de un evento nuevo
    const createEventForm = document.getElementById('createEventForm');
    if (createEventForm) {
        createEventForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await createEvent();
        });
    }

    // Listener para actualizar un evento existente
    const editEventForm = document.getElementById('editEventForm');
    if (editEventForm) {
        editEventForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await updateEvent();
        });
    }
});

// ==========================================
// C.R.U.D DE EVENTOS - ACCIONES AJAX
// ==========================================

// 1. Cargar la tabla de eventos en la columna de la derecha
async function loadAdminEvents() {
    try {
        const response = await fetch('http://localhost:8080/api/events?size=50', {
            headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` }
        });

        // Solución: Manejo directo sin 'throw' local redundante
        if (!response.ok) {
            console.error('Respuesta de red no exitosa al cargar eventos');
            showAdminEventsErrorTable();
            return;
        }

        const data = await response.json();
        const eventsTableBody = document.getElementById('eventsTableBody');
        eventsTableBody.innerHTML = '';

        const eventsList = data.content || data;

        if (eventsList.length === 0) {
            eventsTableBody.innerHTML = `
                <tr>
                    <td colspan="5" class="px-4 py-8 text-center text-gray-500">No hay eventos creados todavía.</td>
                </tr>
            `;
            return;
        }

        eventsList.forEach(event => {
            const dateStr = new Date(event.eventDate).toLocaleString('es-ES', {
                dateStyle: 'short',
                timeStyle: 'short'
            });

            eventsTableBody.innerHTML += `
                <tr>
                    <td class="px-4 py-4 whitespace-nowrap text-sm font-medium text-gray-900">${event.title}</td>
                    <td class="px-4 py-4 whitespace-nowrap text-sm text-gray-500">${dateStr}</td>
                    <td class="px-4 py-4 whitespace-nowrap text-sm text-gray-500">${event.capacity}</td>
                    <td class="px-4 py-4 whitespace-nowrap text-sm text-gray-500">$${event.pricePerTicket}</td>
                    <td class="px-4 py-4 whitespace-nowrap text-sm font-medium text-center flex justify-center gap-3">
                        <button onclick="openEditModal(${JSON.stringify(event).replace(/"/g, '&quot;')})" class="text-blue-600 hover:text-blue-900 flex items-center gap-1">
                            <i class="fas fa-edit"></i> Editar
                        </button>
                        <button onclick="deleteEvent(${event.idEvent})" class="text-red-600 hover:text-red-900 flex items-center gap-1">
                            <i class="fas fa-trash"></i> Eliminar
                        </button>
                    </td>
                </tr>
            `;
        });
    } catch (error) {
        console.error('Error de red cargando eventos para administración:', error);
        showAdminEventsErrorTable();
    }
}

// Función auxiliar para no duplicar código de error visual en la tabla
function showAdminEventsErrorTable() {
    const table = document.getElementById('eventsTableBody');
    if (table) {
        table.innerHTML = `
            <tr>
                <td colspan="5" class="px-4 py-8 text-center text-red-500">Error al cargar la tabla de eventos.</td>
            </tr>
        `;
    }
}

// 2. Enviar el POST para Crear un Evento Nuevo
async function createEvent() {
    const payload = {
        title: document.getElementById('eventTitle').value,
        description: document.getElementById('eventDescription').value,
        pricePerTicket: parseFloat(document.getElementById('eventPrice').value),
        capacity: parseInt(document.getElementById('eventCapacity').value),
        eventDate: document.getElementById('eventDate').value,
        venue: document.getElementById('eventVenue').value
    };

    try {
        const response = await fetch('http://localhost:8080/api/events', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            alert('¡Evento creado exitosamente!');
            document.getElementById('createEventForm').reset();

            // Volvemos a colocar la restricción de fecha mínima tras limpiar
            const eventDateInput = document.getElementById('eventDate');
            if (eventDateInput) {
                eventDateInput.min = new Date().toISOString().substring(0, 16);
            }

            await loadAdminEvents(); // Refrescamos la tabla
        } else {
            const errorData = await response.json();
            alert(`Error al crear evento: ${errorData.message || 'Verifica los campos'}`);
        }
    } catch (error) {
        alert('Error de red al intentar crear el evento.');
    }
}

// 3. Abrir el Modal de Edición cargando los datos
function openEditModal(event) {
    document.getElementById('editEventId').value = event.idEvent;
    document.getElementById('editTitle').value = event.title;
    document.getElementById('editDescription').value = event.description;
    document.getElementById('editPrice').value = event.pricePerTicket;
    document.getElementById('editCapacity').value = event.capacity;
    document.getElementById('editVenue').value = event.venue;

    // Formatear fecha para el input datetime-local del modal
    document.getElementById('editEventDate').value = event.eventDate.substring(0, 16);

    document.getElementById('editEventDate').min = new Date().toISOString().substring(0, 16);

    document.getElementById('editEventModal').classList.remove('hidden');
}

// 4. Cerrar el Modal de Edición
function closeEditModal() {
    document.getElementById('editEventModal').classList.add('hidden');
}

// 5. Enviar petición PUT para actualizar el evento
async function updateEvent() {
    const id = document.getElementById('editEventId').value;
    const payload = {
        title: document.getElementById('editTitle').value,
        description: document.getElementById('editDescription').value,
        pricePerTicket: parseFloat(document.getElementById('editPrice').value),
        capacity: parseInt(document.getElementById('editCapacity').value),
        eventDate: document.getElementById('editEventDate').value,
        venue: document.getElementById('editVenue').value
    };

    try {
        const response = await fetch(`http://localhost:8080/api/events/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            alert('¡Evento actualizado correctamente!');
            closeEditModal();
            await loadAdminEvents(); // Recargar tabla
        } else {
            const errorData = await response.json();
            alert(`Error al actualizar: ${errorData.message || 'Verifica los campos'}`);
        }
    } catch (error) {
        alert('Error de conexión al actualizar el evento.');
    }
}

// 6. Enviar petición DELETE para eliminar el evento
async function deleteEvent(id) {
    if (!confirm('¿Estás seguro de que deseas eliminar este evento de forma permanente?')) return;

    try {
        const response = await fetch(`http://localhost:8080/api/events/${id}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` }
        });

        if (response.ok) {
            alert('Evento eliminado correctamente.');
            await loadAdminEvents(); // Recargar tabla
        } else {
            alert('No se pudo eliminar el evento. Asegúrate de que no tenga reservas asociadas.');
        }
    } catch (error) {
        alert('Error en la comunicación con el servidor.');
    }
}

// ==========================================
// SECCIÓN DE USUARIOS (MODAL)
// ==========================================

// 1. Abrir Modal de Usuarios y disparar petición AJAX con async/await controlado
async function openUsersModal() {
    document.getElementById('usersModal').classList.remove('hidden');
    try {
        await loadUsersList();
    } catch (error) {
        console.error("Error al abrir e iniciar el modal de usuarios:", error);
    }
}

// 2. Cerrar el Modal de Usuarios
function closeUsersModal() {
    document.getElementById('usersModal').classList.add('hidden');
}

// 3. Hacer fetch a la API de usuarios y renderizar la lista en el Modal
async function loadUsersList() {
    try {
        const response = await fetch('http://localhost:8080/api/users', {
            headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` }
        });

        // Solución: Manejo directo sin 'throw' local redundante
        if (!response.ok) {
            console.error('Respuesta de red no exitosa al cargar usuarios');
            showUsersErrorTable();
            return;
        }

        const users = await response.json();
        const usersTableBody = document.getElementById('usersTableBody');
        usersTableBody.innerHTML = '';

        if (users.length === 0) {
            usersTableBody.innerHTML = `
                <tr>
                    <td colspan="3" class="px-4 py-4 text-center text-gray-500">No hay usuarios en la base de datos.</td>
                </tr>
            `;
            return;
        }

        users.forEach(user => {
            usersTableBody.innerHTML += `
                <tr>
                    <td class="px-4 py-3 whitespace-nowrap text-sm text-gray-900">${user.firstname || 'N/A'}</td>
                    <td class="px-4 py-3 whitespace-nowrap text-sm text-gray-500">${user.username}</td>
                    <td class="px-4 py-3 whitespace-nowrap text-sm">
                        <span class="px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                user.role === 'ROLE_ADMIN' ? 'bg-red-100 text-red-800' : 'bg-green-100 text-green-800'
            }">
                            ${user.role}
                        </span>
                    </td>
                </tr>
            `;
        });
    } catch (error) {
        console.error('Error de red al cargar la lista de usuarios:', error);
        showUsersErrorTable();
    }
}

// Función auxiliar para no duplicar código de error visual en la tabla de usuarios
function showUsersErrorTable() {
    const table = document.getElementById('usersTableBody');
    if (table) {
        table.innerHTML = `
            <tr>
                <td colspan="3" class="px-4 py-4 text-center text-red-500">Error al consultar los usuarios.</td>
            </tr>
        `;
    }
}