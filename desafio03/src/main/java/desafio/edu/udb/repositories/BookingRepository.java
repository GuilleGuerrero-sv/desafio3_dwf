package desafio.edu.udb.repositories;

import desafio.edu.udb.models.Booking;
import desafio.edu.udb.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    // Spring crea el SQL: SELECT * FROM bookings WHERE id_user = ?
    List<Booking> findByUser(User user);

    @Query("SELECT COALESCE(SUM(b.numTickets), 0) FROM Booking b WHERE b.event.idEvent = :eventId AND b.status = 'CONFIRMED'")
    Integer getSumOfConfirmedTicketsByEvent(@Param("eventId") Long eventId);
}
