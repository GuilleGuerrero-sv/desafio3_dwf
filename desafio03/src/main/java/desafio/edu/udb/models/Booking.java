package desafio.edu.udb.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import desafio.edu.udb.models.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBooking;

    @ManyToOne // Muchas reservas pertenecen a un usuario
    @JoinColumn(name = "id_user")
    @JsonIgnore
    private User user;

    @ManyToOne // Muchas reservas pertenecen a un evento
    @JoinColumn(name = "id_event")
    private Event event;

    private LocalDateTime bookingDate;
    private Integer numTickets;
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    private BookingStatus status; // CONFIRMED o CANCELLED
}