package desafio.edu.udb.models;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEvent;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDateTime eventDate;
    private String venue;
    private Integer capacity;
    private BigDecimal pricePerTicket;
    @Transient
    private Integer availableCapacity; // Campo dinámico para el JSON
}