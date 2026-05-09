// web/js/events.js

let currentPage = 0;
const pageSize = 4; // Mostraremos de 4 en 4 eventos
let activePricePerTicket = 0; // Guardará temporalmente el precio del evento seleccionado para el modal

// 1. Convertimos el callback del DOMContentLoaded en una función async
document.addEventListener('DOMContentLoaded', async () => {
    try {
        // Ahora usamos await, garantizando que el editor sabe que esperamos la resolución
        await loadEvents(currentPage);
        await loadMyBookings();
    } catch (error) {
        console.error("Error durante la inicialización de eventos:", error);
    }

    // Evento dinámico para actualizar el total en el modal cuando cambia el input de tickets
    const ticketsInput = document.getElementById('bookingTickets');
    if (ticketsInput) {
        ticketsInput.addEventListener('input', updateModalTotalPrice);
        ticketsInput.addEventListener('change', updateModalTotalPrice);
    }

    // Evento al enviar el formulario del Modal
    const bookingForm = document.getElementById('bookingForm');
    if (bookingForm) {
        bookingForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const eventId = document.getElementById('modalEventId').value;
            await bookEvent(eventId);
        });
    }
});

// 2. Convertimos los listeners de los botones de paginación en async/await
document.getElementById('btnPrevPage').addEventListener('click', async () => {
    if (currentPage > 0) {
        currentPage--;
        try {
            await loadEvents(currentPage);
        } catch (error) {
            console.error("Error al paginar hacia atrás:", error);
        }
    }
});

document.getElementById('btnNextPage').addEventListener('click', async () => {
    currentPage++;
    try {
        await loadEvents(currentPage);
    } catch (error) {
        console.error("Error al paginar hacia adelante:", error);
    }
});

// 1. CARGAR EVENTOS CON PAGINACIÓN
async function loadEvents(page) {
    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`${API_BASE_URL}/events?page=${page}&size=${pageSize}`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });

        if (response.ok) {
            const data = await response.json();
            renderEvents(data.content);
            updatePaginationControls(data);
        }
    } catch (error) {
        console.error("Error al cargar eventos:", error);
    }
}

// Renderizar las tarjetas de eventos con la estética original (Colores morados/verdes/rojos)
function renderEvents(events) {
    const container = document.getElementById('eventsContainer');
    container.innerHTML = '';

    if (events.length === 0) {
        container.innerHTML = '<p class="text-gray-500 col-span-2">No hay eventos disponibles por el momento.</p>';
        return;
    }

    events.forEach(event => {
        const dateStr = new Date(event.eventDate).toLocaleString('es-ES', {
            dateStyle: 'long',
            timeStyle: 'short'
        });

        const card = document.createElement('div');
        card.className = 'bg-white p-5 rounded-lg shadow-sm border border-gray-150 flex flex-col justify-between';
        
        // Estética recuperada: Botón púrpura y etiquetas de cupos condicionales en color
        card.innerHTML = `
            <div>
                <h3 class="text-lg font-bold text-purple-950 mb-1">${event.title}</h3>
                <p class="text-xs text-gray-400 mb-3"><i class="fas fa-map-marker-alt"></i> ${event.venue}</p>
                <p class="text-sm text-gray-600 line-clamp-3 mb-4">${event.description}</p>
            </div>
            <div class="border-t pt-3 space-y-2">
                <div class="flex justify-between text-xs text-gray-500">
                    <span><i class="fas fa-calendar-alt"></i> ${dateStr}</span>
                    <span class="font-semibold text-purple-700">$${event.pricePerTicket.toFixed(2)} c/u</span>
                </div>
                <div class="flex justify-between text-xs font-medium ${event.availableCapacity > 0 ? 'text-green-600' : 'text-red-500'}">
                    <span>Disponibles: ${event.availableCapacity} cupos</span>
                    <span>Capacidad: ${event.capacity} total</span>
                </div>
                <button onclick="openBookingModal(${event.idEvent}, '${event.title.replace(/'/g, "\\'")}', ${event.pricePerTicket})" 
                        ${event.availableCapacity === 0 ? 'disabled' : ''}
                        class="w-full mt-2 bg-purple-600 hover:bg-purple-700 text-white text-sm py-2 rounded transition font-medium disabled:opacity-50 disabled:cursor-not-allowed">
                    ${event.availableCapacity === 0 ? 'Agotado' : 'Reservar Entradas'}
                </button>
            </div>
        `;
        container.appendChild(card);
    });
}

// Actualizar textos y estados de los botones de paginación
function updatePaginationControls(pageData) {
    const totalPages = pageData.totalPages;
    currentPage = pageData.number;

    document.getElementById('pageIndicator').textContent = `Página ${currentPage + 1} de ${totalPages || 1}`;
    document.getElementById('btnPrevPage').disabled = pageData.first;
    document.getElementById('btnNextPage').disabled = pageData.last;
}

// ==========================================
// CONTROL DEL MODAL DE RESERVACIÓN DINÁMICA
// ==========================================

function openBookingModal(eventId, eventTitle, pricePerTicket) {
    activePricePerTicket = pricePerTicket; // Guardamos el valor unitario
    document.getElementById('modalEventId').value = eventId;
    document.getElementById('modalEventTitle').textContent = eventTitle;
    document.getElementById('modalEventPrice').textContent = `Precio unitario: $${pricePerTicket.toFixed(2)}`;
    
    const ticketsInput = document.getElementById('bookingTickets');
    ticketsInput.value = 1; // Restablecer a 1 boleto por defecto
    
    updateModalTotalPrice(); // Calcular el total inicial ($price * 1)
    
    document.getElementById('bookingModal').classList.remove('hidden');
}

function closeBookingModal() {
    document.getElementById('bookingModal').classList.add('hidden');
}

// Función que recalcula el total acumulado en pantalla
function updateModalTotalPrice() {
    const numTickets = parseInt(document.getElementById('bookingTickets').value) || 0;
    const totalPrice = numTickets * activePricePerTicket;
    document.getElementById('modalTotalPrice').textContent = `$${totalPrice.toFixed(2)}`;
}

// 2. HACER UNA RESERVA (Se ejecuta al confirmar el modal)
// Busca y reemplaza únicamente esta función en web/js/events.js

async function bookEvent(eventId) {
    const token = localStorage.getItem('token');
    const numTickets = parseInt(document.getElementById('bookingTickets').value);

    // Validación básica previa en el cliente para evitar peticiones absurdas de 0 o negativos
    if (isNaN(numTickets) || numTickets <= 0) {
        alert("Por favor, introduce una cantidad válida de boletos (mínimo 1).");
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/bookings`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ eventId, numTickets })
        });

        if (response.ok) {
            alert('¡Reserva realizada con éxito!');
            closeBookingModal();
            await loadEvents(currentPage); // Recargar eventos para actualizar cupos
            await loadMyBookings();        // Recargar el panel de mis reservas
        } else {
            // INTENTAR LEER EL MENSAJE DE ERROR DEL SERVIDOR
            let errorMessage = "Ocurrió un error inesperado al procesar tu reserva.";
            
            try {
                // 1. Intentamos leerlo como JSON (por si tu API retorna un objeto de error)
                const errorJson = await response.json();
                errorMessage = errorJson.message || errorJson.error || errorMessage;
            } catch (jsonError) {
                try {
                    // 2. Si no es JSON, intentamos leerlo como texto plano
                    const errorText = await response.text();
                    if (errorText && errorText.trim().length > 0) {
                        errorMessage = errorText;
                    }
                } catch (textError) {
                    console.error("No se pudo parsear la respuesta de error del servidor", textError);
                }
            }

            // Mostramos el mensaje exacto enviado por tu backend al usuario final
            alert(`Error al reservar: ${errorMessage}`);
        }
    } catch (error) {
        console.error("Error de red al reservar:", error);
        alert('Error en la comunicación con el servidor. Por favor, revisa tu conexión.');
    }
}

// 3. CARGAR "MIS RESERVAS"
async function loadMyBookings() {
    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`${API_BASE_URL}/bookings/my`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });

        if (response.ok) {
            const bookings = await response.json();
            renderBookings(bookings);
        }
    } catch (error) {
        console.error("Error al cargar reservas:", error);
    }
}

function renderBookings(bookings) {
    const container = document.getElementById('bookingsContainer');
    container.innerHTML = '';

    if (bookings.length === 0) {
        container.innerHTML = '<p class="text-gray-500">No tienes ninguna reserva activa.</p>';
        return;
    }

    bookings.forEach(booking => {
        const isCancelled = booking.status === 'CANCELLED';
        const card = document.createElement('div');
        card.className = `p-4 rounded shadow bg-white border-l-4 ${isCancelled ? 'border-red-400 opacity-60' : 'border-green-500'}`;
        card.innerHTML = `
            <div class="flex justify-between items-start">
                <div>
                    <h4 class="font-bold text-gray-800">${booking.event.title}</h4>
                    <p class="text-xs text-gray-500">Tickets: ${booking.numTickets} | Total: $${booking.totalPrice.toFixed(2)}</p>
                    <p class="text-xs font-semibold mt-1 ${isCancelled ? 'text-red-500' : 'text-green-600'}">
                        Estado: ${booking.status}
                    </p>
                </div>
                ${!isCancelled ? `
                    <button onclick="cancelBooking(${booking.idBooking})" class="text-xs bg-red-100 text-red-600 px-2 py-1 rounded hover:bg-red-200 transition">
                        Cancelar
                    </button>
                ` : ''}
            </div>
        `;
        container.appendChild(card);
    });
}

// 4. CANCELAR RESERVA
async function cancelBooking(bookingId) {
    if (!confirm('¿Estás seguro de que deseas cancelar esta reserva?')) return;

    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`${API_BASE_URL}/bookings/${bookingId}/cancel`, {
            method: 'PATCH',
            headers: { 'Authorization': `Bearer ${token}` }
        });

        if (response.ok) {
            alert('Reserva cancelada.');
            await loadEvents(currentPage);
            await loadMyBookings();
        } else {
            alert('No se pudo cancelar la reserva.');
        }
    } catch (error) {
        console.error("Error al cancelar:", error);
    }
}