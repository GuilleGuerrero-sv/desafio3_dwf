package desafio.edu.udb.repositories;

import desafio.edu.udb.models.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    // Este método ya viene incluido, pero lo declaramos para que sea evidente.
    // Retorna una "Página" de eventos en lugar de una Lista completa.
    Page<Event> findAll(Pageable pageable);
}
