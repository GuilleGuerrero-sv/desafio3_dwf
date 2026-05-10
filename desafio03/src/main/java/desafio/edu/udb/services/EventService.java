package desafio.edu.udb.services;

import desafio.edu.udb.exceptions.ResourceNotFoundException;
import desafio.edu.udb.models.Event;
import desafio.edu.udb.repositories.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import desafio.edu.udb.repositories.BookingRepository;
import desafio.edu.udb.dto.EventRequest;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    // Obtener todos los eventos paginados
    public Page<Event> getAllEvents(Pageable pageable) {
        Page<Event> events = eventRepository.findAll(pageable);
        events.forEach(event -> {
            Integer vendidos = bookingRepository.getSumOfConfirmedTicketsByEvent(event.getIdEvent());
            event.setAvailableCapacity(event.getCapacity() - vendidos);
        });
        return events;
    }

    // Obtener un evento por ID
    public Event getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El evento con ID " + id + " no existe."));
        Integer vendidos = bookingRepository.getSumOfConfirmedTicketsByEvent(event.getIdEvent());
        event.setAvailableCapacity(event.getCapacity() - vendidos);
        return event;
    }

    // Crear evento (Solo Admin)
    public Event createEvent(EventRequest request) {
        // Convertimos el DTO a la Entidad de Base de Datos
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setPricePerTicket(request.getPricePerTicket());
        event.setCapacity(request.getCapacity());
        event.setEventDate(request.getEventDate());
        event.setVenue(request.getVenue());

        // Guardamos de forma segura en la base de datos
        return eventRepository.save(event);
    }

    // Actualizar evento (Solo Admin)
    public Event updateEvent(Long id, Event eventDetails) {
        Event event = getEventById(id);
        event.setTitle(eventDetails.getTitle());
        event.setDescription(eventDetails.getDescription());
        event.setEventDate(eventDetails.getEventDate());
        event.setVenue(eventDetails.getVenue());
        event.setCapacity(eventDetails.getCapacity());
        event.setPricePerTicket(eventDetails.getPricePerTicket());
        return eventRepository.save(event);
    }

    // Eliminar evento (Solo Admin)
    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }
}
