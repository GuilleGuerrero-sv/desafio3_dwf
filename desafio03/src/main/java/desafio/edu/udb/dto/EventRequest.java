package desafio.edu.udb.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EventRequest {

    @NotBlank(message = "El título del evento es obligatorio")
    private String title;

    @NotBlank(message = "La descripción del evento es obligatoria")
    private String description;

    @NotNull(message = "El precio por ticket es obligatorio")
    @Min(value = 1, message = "El precio no puede ser negativo")
    private BigDecimal pricePerTicket;

    @NotNull(message = "La capacidad total es obligatoria")
    @Min(value = 1, message = "La capacidad debe ser de al menos 1 cupo")
    private Integer capacity;

    @NotNull(message = "La fecha del evento es obligatoria")
    @Future(message = "La fecha del evento debe ser una fecha futura") // <-- Aquí controlamos el viaje en el tiempo
    private LocalDateTime eventDate;

    @NotBlank(message = "El lugar (venue) es obligatorio")
    private String venue;
}