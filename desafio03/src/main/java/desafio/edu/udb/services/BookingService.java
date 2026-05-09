package desafio.edu.udb.services;

import desafio.edu.udb.models.Booking;
import desafio.edu.udb.models.Event;
import desafio.edu.udb.models.User;
import desafio.edu.udb.models.enums.BookingStatus;
import desafio.edu.udb.repositories.BookingRepository;
import desafio.edu.udb.repositories.EventRepository;
import desafio.edu.udb.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional // Asegura que si algo falla, no se guarde nada a medias
    public Booking createBooking(Long eventId, Integer numTickets, String username) {
        // 1. Obtener al usuario y al evento
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        // 2. Validar disponibilidad de cupos
        Integer ticketsVendidos = bookingRepository.getSumOfConfirmedTicketsByEvent(eventId);
        if (ticketsVendidos + numTickets > event.getCapacity()) {
            throw new IllegalArgumentException("No hay cupos suficientes. Cupos disponibles: "
                    + (event.getCapacity() - ticketsVendidos));
        }

        // 3. Crear la reserva
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(event);
        booking.setNumTickets(numTickets);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);

        // 4. Calcular el total automáticamente: cantidad * precio
        BigDecimal total = event.getPricePerTicket().multiply(new BigDecimal(numTickets));
        booking.setTotalPrice(total);

        // 5. Guardar en la DB
        return bookingRepository.save(booking);
    }

    // Obtener las reservas de un usuario específico
    public List<Booking> getMyBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return bookingRepository.findByUser(user);
    }

    // "Soft Delete": Cambiar estado a CANCELLED en lugar de borrar
    @Transactional
    public void cancelBooking(Long bookingId, String username) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        // Verificar que la reserva le pertenece al usuario que intenta cancelarla
        if (!booking.getUser().getUsername().equals(username)) {
            throw new RuntimeException("No tienes permiso para cancelar esta reserva");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }
}
