package desafio.edu.udb.repositories;

import desafio.edu.udb.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Spring crea automáticamente la consulta SQL: SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);
}