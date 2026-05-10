package desafio.edu.udb.controllers;

import desafio.edu.udb.dto.EventRequest;
import desafio.edu.udb.models.Event;
import desafio.edu.udb.services.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "event-controller", description = "Gestión de eventos. Lectura pública; creación, edición y eliminación requieren rol ADMIN.")
public class EventController {

    private final EventService eventService;

    @Operation(
        summary = "Listar todos los eventos (paginado)",
        description = """
            Retorna todos los eventos disponibles con paginación.
            El campo `availableCapacity` se calcula dinámicamente restando los tickets confirmados.

            **Acceso:** Público — no requiere token.

            **Parámetros de paginación:**
            - `page` — número de página (inicia en 0)
            - `size` — cantidad de registros por página
            - `sort` — campo y dirección (ej: `eventDate,asc`)

            **Ejemplo:** `GET /api/events?page=0&size=5&sort=eventDate,asc`
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de eventos retornada correctamente",
            content = @Content(examples = @ExampleObject(value = """
                {
                  "content": [
                    {
                      "idEvent": 1,
                      "title": "Concierto Rock 2025",
                      "description": "Gran concierto en el estadio nacional",
                      "eventDate": "2025-12-15T20:00:00",
                      "venue": "Estadio Nacional",
                      "capacity": 500,
                      "pricePerTicket": 25.00,
                      "availableCapacity": 480
                    }
                  ],
                  "totalElements": 1,
                  "totalPages": 1,
                  "number": 0,
                  "size": 5
                }
                """)))
    })
    @GetMapping
    public Page<Event> getAllEvents(@ParameterObject Pageable pageable) {
        return eventService.getAllEvents(pageable);
    }

    @Operation(
        summary = "Obtener evento por ID",
        description = """
            Retorna un único evento con todos sus detalles, incluyendo `availableCapacity` calculado en tiempo real.

            **Acceso:** Público — no requiere token.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Evento encontrado",
            content = @Content(schema = @Schema(implementation = Event.class),
                examples = @ExampleObject(value = """
                    {
                      "idEvent": 1,
                      "title": "Concierto Rock 2025",
                      "description": "Gran concierto en el estadio nacional",
                      "eventDate": "2025-12-15T20:00:00",
                      "venue": "Estadio Nacional",
                      "capacity": 500,
                      "pricePerTicket": 25.00,
                      "availableCapacity": 480
                    }
                    """))),
        @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    @GetMapping("/{id}")
    public Event getEventById(
            @Parameter(description = "ID del evento a consultar", example = "1")
            @PathVariable Long id) {
        return eventService.getEventById(id);
    }

    @Operation(
        summary = "Crear nuevo evento",
        description = """
            Crea un nuevo evento. Todos los campos son requeridos.

            **Acceso:** Solo `ROLE_ADMIN`. Requiere token JWT.

            **Validaciones:**
            - `title`, `description`, `venue` — no pueden estar vacíos
            - `pricePerTicket` — mínimo 1
            - `capacity` — mínimo 1
            - `eventDate` — debe ser una fecha futura
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Evento creado exitosamente",
            content = @Content(schema = @Schema(implementation = Event.class),
                examples = @ExampleObject(value = """
                    {
                      "idEvent": 4,
                      "title": "Festival Gastronómico",
                      "description": "Lo mejor de la gastronomía salvadoreña",
                      "eventDate": "2025-11-20T12:00:00",
                      "venue": "Plaza Morazán",
                      "capacity": 200,
                      "pricePerTicket": 15.00,
                      "availableCapacity": 200
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(examples = @ExampleObject(value = """
                    { "message": "eventDate: must be a future date" }
                    """))),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado — se requiere rol ADMIN")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Event> createEvent(@Valid @RequestBody EventRequest eventRequest) {
        Event newEvent = eventService.createEvent(eventRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(newEvent);
    }

    @Operation(
        summary = "Actualizar evento existente",
        description = """
            Actualiza todos los campos de un evento por su ID.
            Se deben enviar todos los campos del evento en el cuerpo de la petición.

            **Acceso:** Solo `ROLE_ADMIN`. Requiere token JWT.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Evento actualizado correctamente",
            content = @Content(schema = @Schema(implementation = Event.class))),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado — se requiere rol ADMIN"),
        @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Event updateEvent(
            @Parameter(description = "ID del evento a actualizar", example = "1")
            @PathVariable Long id,
            @RequestBody Event event) {
        return eventService.updateEvent(id, event);
    }

    @Operation(
        summary = "Eliminar evento",
        description = """
            Elimina permanentemente un evento por su ID.

            **Acceso:** Solo `ROLE_ADMIN`. Requiere token JWT.

            > ⚠️ Esta acción es irreversible.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Evento eliminado correctamente (sin contenido)"),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado — se requiere rol ADMIN"),
        @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public void deleteEvent(
            @Parameter(description = "ID del evento a eliminar", example = "1")
            @PathVariable Long id) {
        eventService.deleteEvent(id);
    }
}
