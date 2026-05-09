package desafio.edu.udb.controllers;

import desafio.edu.udb.models.Booking;
import desafio.edu.udb.services.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "booking-controller", description = "Gestión de reservas. Todos los endpoints requieren token JWT.")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;

    @Operation(
        summary = "Crear una reserva",
        description = """
            Crea una nueva reserva para el usuario autenticado en el evento indicado.
            El usuario se obtiene automáticamente del token JWT — no es necesario enviarlo.

            **Acceso:** Cualquier usuario autenticado (`ROLE_USER` o `ROLE_ADMIN`).

            **Body requerido:**
            ```json
            {
              "eventId": 1,
              "numTickets": 2
            }
            ```

            **Validaciones:**
            - El evento debe existir
            - Debe haber suficiente `availableCapacity` para los tickets solicitados
            - El `totalPrice` se calcula automáticamente: `pricePerTicket × numTickets`
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reserva creada exitosamente con estado CONFIRMED",
            content = @Content(schema = @Schema(implementation = Booking.class),
                examples = @ExampleObject(value = """
                    {
                      "idBooking": 5,
                      "event": {
                        "idEvent": 1,
                        "title": "Concierto Rock 2025",
                        "venue": "Estadio Nacional"
                      },
                      "bookingDate": "2025-05-08T14:30:00",
                      "numTickets": 2,
                      "totalPrice": 50.00,
                      "status": "CONFIRMED"
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "Sin capacidad disponible o datos inválidos",
            content = @Content(examples = @ExampleObject(value = """
                    { "message": "No hay suficientes tickets disponibles para este evento." }
                    """))),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido")
    })
    @PostMapping
    public Booking createBooking(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "ID del evento y cantidad de tickets a reservar",
                content = @Content(examples = @ExampleObject(value = """
                    {
                      "eventId": 1,
                      "numTickets": 2
                    }
                    """)))
            @RequestBody Map<String, Object> payload,
            Authentication authentication) {
        Long eventId = Long.valueOf(payload.get("eventId").toString());
        Integer numTickets = Integer.valueOf(payload.get("numTickets").toString());
        String username = authentication.getName();
        return bookingService.createBooking(eventId, numTickets, username);
    }

    @Operation(
        summary = "Ver mis reservas",
        description = """
            Retorna todas las reservas del usuario autenticado, incluyendo las canceladas.
            El usuario se identifica automáticamente desde el token JWT.

            **Acceso:** Cualquier usuario autenticado (`ROLE_USER` o `ROLE_ADMIN`).
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de reservas del usuario",
            content = @Content(schema = @Schema(implementation = Booking.class),
                examples = @ExampleObject(value = """
                    [
                      {
                        "idBooking": 5,
                        "event": {
                          "idEvent": 1,
                          "title": "Concierto Rock 2025",
                          "venue": "Estadio Nacional"
                        },
                        "bookingDate": "2025-05-08T14:30:00",
                        "numTickets": 2,
                        "totalPrice": 50.00,
                        "status": "CONFIRMED"
                      },
                      {
                        "idBooking": 3,
                        "event": {
                          "idEvent": 2,
                          "title": "Teatro Nacional"
                        },
                        "bookingDate": "2025-04-20T10:00:00",
                        "numTickets": 1,
                        "totalPrice": 12.00,
                        "status": "CANCELLED"
                      }
                    ]
                    """))),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido")
    })
    @GetMapping("/my")
    public List<Booking> getMyBookings(Authentication authentication) {
        return bookingService.getMyBookings(authentication.getName());
    }

    @Operation(
        summary = "Cancelar una reserva",
        description = """
            Cancela una reserva cambiando su estado a `CANCELLED` (soft delete — el registro no se elimina).
            Los tickets cancelados vuelven a estar disponibles en el evento.

            **Acceso:** Solo el propietario de la reserva puede cancelarla.
            Si el usuario intenta cancelar una reserva que no le pertenece, la operación falla.

            **Retorna:** Sin contenido (HTTP 204).
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Reserva cancelada correctamente (sin contenido)"),
        @ApiResponse(responseCode = "400", description = "La reserva no pertenece al usuario autenticado",
            content = @Content(examples = @ExampleObject(value = """
                    { "message": "No tienes permiso para cancelar esta reserva." }
                    """))),
        @ApiResponse(responseCode = "401", description = "Token JWT no proporcionado o inválido"),
        @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    })
    @PatchMapping("/{id}/cancel")
    public void cancelBooking(
            @Parameter(description = "ID de la reserva a cancelar", example = "5")
            @PathVariable Long id,
            Authentication authentication) {
        bookingService.cancelBooking(id, authentication.getName());
    }
}
